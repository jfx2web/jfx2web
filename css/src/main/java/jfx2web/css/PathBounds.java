package jfx2web.css;

/** The bounds of an SVG path: left, top, right, bottom. A curve counts with points on it. */
final class PathBounds {
    private final String path;
    private int at;
    private final double[] box = {Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};

    private PathBounds(String path) { this.path = path; }

    static double[] of(String path) {
        var p = new PathBounds(path);
        p.read();
        return p.box;
    }

    private void read() {
        double x = 0, y = 0, startX = 0, startY = 0, lastX = 0, lastY = 0;
        var command = 'M';
        var before = ' ';
        while (more()) {
            var c = path.charAt(at);
            if (Character.isLetter(c)) { command = c; at++; }
            else if (before == 'Z') throw new IllegalArgumentException("a number after Z in the path");
            var kind = Character.toUpperCase(command);
            double dx = command == kind ? 0 : x, dy = command == kind ? 0 : y;
            switch (kind) {
                case 'M', 'L' -> {
                    double toX = dx + number(), toY = dy + number();
                    x = toX; y = toY;
                    if (kind == 'M') { startX = x; startY = y; command = command == 'M' ? 'L' : 'l'; }
                }
                case 'H' -> x = dx + number();
                case 'V' -> y = dy + number();
                case 'C', 'S' -> {
                    var follows = before == 'C' || before == 'S';
                    double ax = kind == 'C' ? dx + number() : follows ? 2 * x - lastX : x, ay = kind == 'C' ? dy + number() : follows ? 2 * y - lastY : y;
                    lastX = dx + number(); lastY = dy + number();
                    double toX = dx + number(), toY = dy + number();
                    cubic(x, y, ax, ay, lastX, lastY, toX, toY);
                    x = toX; y = toY;
                }
                case 'Q', 'T' -> {
                    var follows = before == 'Q' || before == 'T';
                    double cx = kind == 'Q' ? dx + number() : follows ? 2 * x - lastX : x, cy = kind == 'Q' ? dy + number() : follows ? 2 * y - lastY : y;
                    double toX = dx + number(), toY = dy + number();
                    cubic(x, y, x + (cx - x) * 2 / 3, y + (cy - y) * 2 / 3, toX + (cx - toX) * 2 / 3, toY + (cy - toY) * 2 / 3, toX, toY);
                    lastX = cx; lastY = cy;
                    x = toX; y = toY;
                }
                case 'A' -> {
                    double rx = Math.abs(number()), ry = Math.abs(number()), turn = Math.toRadians(number());
                    boolean large = flag(), sweep = flag();
                    double toX = dx + number(), toY = dy + number();
                    if (rx > 0 && ry > 0 && (x != toX || y != toY)) arc(x, y, rx, ry, turn, large, sweep, toX, toY);
                    x = toX; y = toY;
                }
                case 'Z' -> { x = startX; y = startY; }
                default -> throw new IllegalArgumentException("path command " + command + " is not read here");
            }
            add(x, y);
            before = kind;
        }
    }

    private void cubic(double x, double y, double ax, double ay, double bx, double by, double toX, double toY) {
        for (var i = 1; i < 32; i++) {
            double t = i / 32.0, u = 1 - t, p = u * u * u, q = 3 * u * u * t, r = 3 * u * t * t, s = t * t * t;
            add(p * x + q * ax + r * bx + s * toX, p * y + q * ay + r * by + s * toY);
        }
    }

    /** From the end points to the centre, as the SVG specification does it (F.6.5). */
    private void arc(double x, double y, double rx, double ry, double turn, boolean large, boolean sweep, double toX, double toY) {
        double cos = Math.cos(turn), sin = Math.sin(turn), hx = (x - toX) / 2, hy = (y - toY) / 2;
        double px = cos * hx + sin * hy, py = cos * hy - sin * hx;
        var over = px * px / (rx * rx) + py * py / (ry * ry);
        if (over > 1) { rx *= Math.sqrt(over); ry *= Math.sqrt(over); }
        double across = rx * rx * py * py + ry * ry * px * px;
        var k = Math.sqrt(Math.max(0, (rx * rx * ry * ry - across) / across)) * (large == sweep ? -1 : 1);
        double cx = k * rx * py / ry, cy = -k * ry * px / rx;
        double from = Math.atan2((py - cy) / ry, (px - cx) / rx), by = Math.atan2((-py - cy) / ry, (-px - cx) / rx) - from;
        if (sweep && by < 0) by += 2 * Math.PI;
        if (!sweep && by > 0) by -= 2 * Math.PI;
        for (var i = 1; i < 32; i++) {
            double a = from + by * i / 32, ex = rx * Math.cos(a) + cx, ey = ry * Math.sin(a) + cy;
            add(cos * ex - sin * ey + (x + toX) / 2, sin * ex + cos * ey + (y + toY) / 2);
        }
    }

    /** One digit, which the next number may follow without a space. */
    private boolean flag() {
        if (!more()) throw new IllegalArgumentException("the path ends too early");
        return path.charAt(at++) == '1';
    }

    private void add(double x, double y) {
        box[0] = Math.min(box[0], x); box[1] = Math.min(box[1], y);
        box[2] = Math.max(box[2], x); box[3] = Math.max(box[3], y);
    }

    private boolean more() {
        while (at < path.length() && (path.charAt(at) == ',' || Character.isWhitespace(path.charAt(at)))) at++;
        return at < path.length();
    }

    /** SVG writes numbers without a space between them: "8c1.1 0 2-.9 2-2s-.9-2". */
    private double number() {
        if (!more()) throw new IllegalArgumentException("the path ends too early");
        var from = at;
        var point = false;
        for (; at < path.length(); at++) {
            var c = path.charAt(at);
            var exponent = at > from && (path.charAt(at - 1) == 'e' || path.charAt(at - 1) == 'E');
            if (Character.isDigit(c) || (c == '-' || c == '+') && (at == from || exponent) || (c == 'e' || c == 'E') && at > from) continue;
            if (c != '.' || point) break;
            point = true;
        }
        if (at == from) throw new IllegalArgumentException("not a number in the path: " + path.substring(from));
        return Double.parseDouble(path.substring(from, at));
    }
}
