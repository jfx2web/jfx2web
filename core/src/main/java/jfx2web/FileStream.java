package jfx2web;

import java.io.IOException;
import java.io.InputStream;

/** A file beside a class whose picture's size is known: a picture made of it is loaded by the browser, and only who reads it makes the page wait for the bytes. */
public final class FileStream extends InputStream {
    public final String address;
    private InputStream bytes;

    FileStream(String address) { this.address = address; }

    private InputStream bytes() throws IOException {
        if (bytes == null) bytes = Resources.read(address);
        if (bytes == null) throw new IOException("not read: " + address);
        return bytes;
    }

    @Override public int read() throws IOException { return bytes().read(); }
    @Override public int read(byte[] to, int from, int length) throws IOException { return bytes().read(to, from, length); }
    @Override public int available() throws IOException { return bytes().available(); }
}
