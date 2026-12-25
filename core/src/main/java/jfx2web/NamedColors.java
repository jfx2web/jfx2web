package jfx2web;

import javafx.scene.paint.Color;

/** JavaFX's named colours, inherited by Color so that Color.RED reads as in JavaFX; values read from JavaFX 25. */
public interface NamedColors {
    Color
        TRANSPARENT = new Color(0, 0, 0, 0), ALICEBLUE = Color.web_hex(0xf0f8ff), ANTIQUEWHITE = Color.web_hex(0xfaebd7), AQUA = Color.web_hex(0x00ffff), 
        AQUAMARINE = Color.web_hex(0x7fffd4), AZURE = Color.web_hex(0xf0ffff), BEIGE = Color.web_hex(0xf5f5dc), BISQUE = Color.web_hex(0xffe4c4), 
        BLACK = Color.web_hex(0x000000), BLANCHEDALMOND = Color.web_hex(0xffebcd), BLUE = Color.web_hex(0x0000ff), BLUEVIOLET = Color.web_hex(0x8a2be2), 
        BROWN = Color.web_hex(0xa52a2a), BURLYWOOD = Color.web_hex(0xdeb887), CADETBLUE = Color.web_hex(0x5f9ea0), CHARTREUSE = Color.web_hex(0x7fff00), 
        CHOCOLATE = Color.web_hex(0xd2691e), CORAL = Color.web_hex(0xff7f50), CORNFLOWERBLUE = Color.web_hex(0x6495ed), CORNSILK = Color.web_hex(0xfff8dc), 
        CRIMSON = Color.web_hex(0xdc143c), CYAN = Color.web_hex(0x00ffff), DARKBLUE = Color.web_hex(0x00008b), DARKCYAN = Color.web_hex(0x008b8b), 
        DARKGOLDENROD = Color.web_hex(0xb8860b), DARKGRAY = Color.web_hex(0xa9a9a9), DARKGREEN = Color.web_hex(0x006400), DARKGREY = Color.web_hex(0xa9a9a9), 
        DARKKHAKI = Color.web_hex(0xbdb76b), DARKMAGENTA = Color.web_hex(0x8b008b), DARKOLIVEGREEN = Color.web_hex(0x556b2f), DARKORANGE = Color.web_hex(0xff8c00), 
        DARKORCHID = Color.web_hex(0x9932cc), DARKRED = Color.web_hex(0x8b0000), DARKSALMON = Color.web_hex(0xe9967a), DARKSEAGREEN = Color.web_hex(0x8fbc8f), 
        DARKSLATEBLUE = Color.web_hex(0x483d8b), DARKSLATEGRAY = Color.web_hex(0x2f4f4f), DARKSLATEGREY = Color.web_hex(0x2f4f4f), 
        DARKTURQUOISE = Color.web_hex(0x00ced1), DARKVIOLET = Color.web_hex(0x9400d3), DEEPPINK = Color.web_hex(0xff1493), DEEPSKYBLUE = Color.web_hex(0x00bfff), 
        DIMGRAY = Color.web_hex(0x696969), DIMGREY = Color.web_hex(0x696969), DODGERBLUE = Color.web_hex(0x1e90ff), FIREBRICK = Color.web_hex(0xb22222), 
        FLORALWHITE = Color.web_hex(0xfffaf0), FORESTGREEN = Color.web_hex(0x228b22), FUCHSIA = Color.web_hex(0xff00ff), GAINSBORO = Color.web_hex(0xdcdcdc), 
        GHOSTWHITE = Color.web_hex(0xf8f8ff), GOLD = Color.web_hex(0xffd700), GOLDENROD = Color.web_hex(0xdaa520), GRAY = Color.web_hex(0x808080), 
        GREEN = Color.web_hex(0x008000), GREENYELLOW = Color.web_hex(0xadff2f), GREY = Color.web_hex(0x808080), HONEYDEW = Color.web_hex(0xf0fff0), 
        HOTPINK = Color.web_hex(0xff69b4), INDIANRED = Color.web_hex(0xcd5c5c), INDIGO = Color.web_hex(0x4b0082), IVORY = Color.web_hex(0xfffff0), 
        KHAKI = Color.web_hex(0xf0e68c), LAVENDER = Color.web_hex(0xe6e6fa), LAVENDERBLUSH = Color.web_hex(0xfff0f5), LAWNGREEN = Color.web_hex(0x7cfc00), 
        LEMONCHIFFON = Color.web_hex(0xfffacd), LIGHTBLUE = Color.web_hex(0xadd8e6), LIGHTCORAL = Color.web_hex(0xf08080), LIGHTCYAN = Color.web_hex(0xe0ffff), 
        LIGHTGOLDENRODYELLOW = Color.web_hex(0xfafad2), LIGHTGRAY = Color.web_hex(0xd3d3d3), LIGHTGREEN = Color.web_hex(0x90ee90), LIGHTGREY = Color.web_hex(0xd3d3d3), 
        LIGHTPINK = Color.web_hex(0xffb6c1), LIGHTSALMON = Color.web_hex(0xffa07a), LIGHTSEAGREEN = Color.web_hex(0x20b2aa), LIGHTSKYBLUE = Color.web_hex(0x87cefa), 
        LIGHTSLATEGRAY = Color.web_hex(0x778899), LIGHTSLATEGREY = Color.web_hex(0x778899), LIGHTSTEELBLUE = Color.web_hex(0xb0c4de), 
        LIGHTYELLOW = Color.web_hex(0xffffe0), LIME = Color.web_hex(0x00ff00), LIMEGREEN = Color.web_hex(0x32cd32), LINEN = Color.web_hex(0xfaf0e6), 
        MAGENTA = Color.web_hex(0xff00ff), MAROON = Color.web_hex(0x800000), MEDIUMAQUAMARINE = Color.web_hex(0x66cdaa), MEDIUMBLUE = Color.web_hex(0x0000cd), 
        MEDIUMORCHID = Color.web_hex(0xba55d3), MEDIUMPURPLE = Color.web_hex(0x9370db), MEDIUMSEAGREEN = Color.web_hex(0x3cb371), 
        MEDIUMSLATEBLUE = Color.web_hex(0x7b68ee), MEDIUMSPRINGGREEN = Color.web_hex(0x00fa9a), MEDIUMTURQUOISE = Color.web_hex(0x48d1cc), 
        MEDIUMVIOLETRED = Color.web_hex(0xc71585), MIDNIGHTBLUE = Color.web_hex(0x191970), MINTCREAM = Color.web_hex(0xf5fffa), MISTYROSE = Color.web_hex(0xffe4e1), 
        MOCCASIN = Color.web_hex(0xffe4b5), NAVAJOWHITE = Color.web_hex(0xffdead), NAVY = Color.web_hex(0x000080), OLDLACE = Color.web_hex(0xfdf5e6), 
        OLIVE = Color.web_hex(0x808000), OLIVEDRAB = Color.web_hex(0x6b8e23), ORANGE = Color.web_hex(0xffa500), ORANGERED = Color.web_hex(0xff4500), 
        ORCHID = Color.web_hex(0xda70d6), PALEGOLDENROD = Color.web_hex(0xeee8aa), PALEGREEN = Color.web_hex(0x98fb98), PALETURQUOISE = Color.web_hex(0xafeeee), 
        PALEVIOLETRED = Color.web_hex(0xdb7093), PAPAYAWHIP = Color.web_hex(0xffefd5), PEACHPUFF = Color.web_hex(0xffdab9), PERU = Color.web_hex(0xcd853f), 
        PINK = Color.web_hex(0xffc0cb), PLUM = Color.web_hex(0xdda0dd), POWDERBLUE = Color.web_hex(0xb0e0e6), PURPLE = Color.web_hex(0x800080), 
        RED = Color.web_hex(0xff0000), ROSYBROWN = Color.web_hex(0xbc8f8f), ROYALBLUE = Color.web_hex(0x4169e1), SADDLEBROWN = Color.web_hex(0x8b4513), 
        SALMON = Color.web_hex(0xfa8072), SANDYBROWN = Color.web_hex(0xf4a460), SEAGREEN = Color.web_hex(0x2e8b57), SEASHELL = Color.web_hex(0xfff5ee), 
        SIENNA = Color.web_hex(0xa0522d), SILVER = Color.web_hex(0xc0c0c0), SKYBLUE = Color.web_hex(0x87ceeb), SLATEBLUE = Color.web_hex(0x6a5acd), 
        SLATEGRAY = Color.web_hex(0x708090), SLATEGREY = Color.web_hex(0x708090), SNOW = Color.web_hex(0xfffafa), SPRINGGREEN = Color.web_hex(0x00ff7f), 
        STEELBLUE = Color.web_hex(0x4682b4), TAN = Color.web_hex(0xd2b48c), TEAL = Color.web_hex(0x008080), THISTLE = Color.web_hex(0xd8bfd8), 
        TOMATO = Color.web_hex(0xff6347), TURQUOISE = Color.web_hex(0x40e0d0), VIOLET = Color.web_hex(0xee82ee), WHEAT = Color.web_hex(0xf5deb3), 
        WHITE = Color.web_hex(0xffffff), WHITESMOKE = Color.web_hex(0xf5f5f5), YELLOW = Color.web_hex(0xffff00), YELLOWGREEN = Color.web_hex(0x9acd32);
}
