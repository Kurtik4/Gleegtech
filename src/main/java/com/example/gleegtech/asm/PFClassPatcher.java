package com.example.gleegtech.asm;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/**
 * Rewrites a class file's constant pool so that the CoFH RF API types become the GleegTech PF types
 * and Forestry's " RF" GUI labels become " PF".
 *
 * Every reference to a type in a class file (superclass, interfaces, field/method descriptors,
 * method owners, stack-map frames, signatures, annotations) goes through a CONSTANT_Utf8 entry,
 * so replacing the text inside those entries re-targets the whole class consistently. Constant-pool
 * indices never change, therefore the rest of the class file is copied byte for byte.
 */
public final class PFClassPatcher {

    private static final String RF = "cofh/api/energy/";
    private static final String PF = "com/example/gleegtech/api/pf/";

    /** old -> new, longest/most specific first. Order does not matter because no name is a prefix of another. */
    private static final String[][] TYPE_MAP = {
            { RF + "IEnergyConnection", PF + "IPFConnection" },
            { RF + "IEnergyReceiver", PF + "IPFReceiver" },
            { RF + "IEnergyProvider", PF + "IPFProvider" },
            { RF + "IEnergyHandler", PF + "IPFHandler" },
            { RF + "IEnergyStorage", PF + "IPFStorage" },
            { RF + "EnergyStorage", PF + "PFStorage" }, };

    /** Forestry draws these in its GUIs: "<n> RF" and "<n> RF/t". Exact whole-string match only. */
    private static final String[][] TEXT_MAP = {
            { " RF/t", " PF/t" },
            { " RF", " PF" }, };

    private PFClassPatcher() {
    }

    /** Cheap pre-check so untouched classes are never re-written. */
    public static boolean mightNeedPatch(byte[] classBytes) {
        return indexOf(classBytes, RF.getBytes(ISO)) >= 0 || indexOf(classBytes, " RF".getBytes(ISO)) >= 0;
    }

    /** @return patched bytes, or the SAME array instance if nothing had to change. */
    public static byte[] patch(byte[] in) {
        try {
            return doPatch(in);
        } catch (IOException e) {
            throw new RuntimeException("GleegTech PF patcher: malformed class file", e);
        }
    }

    private static final java.nio.charset.Charset ISO = java.nio.charset.Charset.forName("ISO-8859-1");

    private static byte[] doPatch(byte[] in) throws IOException {
        DataInputStream din = new DataInputStream(new ByteArrayInputStream(in));
        ByteArrayOutputStream bos = new ByteArrayOutputStream(in.length + 256);
        DataOutputStream out = new DataOutputStream(bos);

        out.writeInt(din.readInt()); // magic
        out.writeShort(din.readUnsignedShort()); // minor
        out.writeShort(din.readUnsignedShort()); // major
        int count = din.readUnsignedShort();
        out.writeShort(count);

        boolean changed = false;
        for (int i = 1; i < count; i++) {
            int tag = din.readUnsignedByte();
            out.writeByte(tag);
            switch (tag) {
            case 1: { // Utf8
                int len = din.readUnsignedShort();
                byte[] data = new byte[len];
                din.readFully(data);
                byte[] repl = patchUtf8(data);
                if (repl != data) {
                    changed = true;
                }
                out.writeShort(repl.length);
                out.write(repl);
                break;
            }
            case 3: // Integer
            case 4: // Float
            case 9: // Fieldref
            case 10: // Methodref
            case 11: // InterfaceMethodref
            case 12: // NameAndType
            case 17: // Dynamic (Java 11+; same 2-index layout as InvokeDynamic)
            case 18: // InvokeDynamic
                copy(din, out, 4);
                break;
            case 5: // Long
            case 6: // Double
                copy(din, out, 8);
                i++; // takes two constant-pool slots
                break;
            case 7: // Class
            case 8: // String
            case 16: // MethodType
                copy(din, out, 2);
                break;
            case 14: // String Constant (Java 10+; one index + one byte of flags)
            case 15: // MethodHandle
                copy(din, out, 3);
                break;
            case 13: // Integer Constant (Java 10+; four raw bytes)
                copy(din, out, 4);
                break;
            case 19: // Module (Java 9+)
            case 20: // Package (Java 9+)
                copy(din, out, 1);
                break;
            default:
                throw new IOException("Unknown constant pool tag " + tag + " at index " + i);
            }
        }

        if (!changed) {
            return in;
        }

        // everything after the constant pool is copied verbatim
        byte[] rest = new byte[din.available()];
        din.readFully(rest);
        out.write(rest);
        out.flush();
        return bos.toByteArray();
    }

    private static void copy(DataInputStream din, DataOutputStream out, int n) throws IOException {
        byte[] b = new byte[n];
        din.readFully(b);
        out.write(b);
    }

    /** @return the same array if no change, otherwise a new one (ASCII-only edits, other bytes preserved). */
    private static byte[] patchUtf8(byte[] data) {
        // whole-string text labels
        for (String[] t : TEXT_MAP) {
            if (data.length == t[0].length() && new String(data, ISO).equals(t[0])) {
                return t[1].getBytes(ISO);
            }
        }
        if (indexOf(data, RF.getBytes(ISO)) < 0) {
            return data;
        }
        // ISO-8859-1 maps bytes 1:1 to chars, so this is lossless for any modified-UTF-8 content
        String s = new String(data, ISO);
        String r = s;
        for (String[] m : TYPE_MAP) {
            r = r.replace(m[0], m[1]);
        }
        if (r.equals(s)) {
            return data;
        }
        return r.getBytes(ISO);
    }

    private static int indexOf(byte[] hay, byte[] needle) {
        outer:
        for (int i = 0; i <= hay.length - needle.length; i++) {
            for (int j = 0; j < needle.length; j++) {
                if (hay[i + j] != needle[j]) {
                    continue outer;
                }
            }
            return i;
        }
        return -1;
    }
}
