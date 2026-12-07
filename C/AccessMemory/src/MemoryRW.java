import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/* ******************************************************************************************
    MemoryRW (Java port of MemoryRW.h / MemoryRW.c)

    Java has no pointers, so we cannot read/write real memory at an arbitrary address.

    EMULATION:
        The "memory" of this program is emulated by one little-endian java.nio.ByteBuffer
        (like Intel x86_64).  An "address" is simply a long, which is an index into this
        ByteBuffer (shifted by a fake base address, see MEMORY_BASE).
        The global variables of main.c (cVar, sVar, ..., arr, date, pArr, pDate) live in
        this emulated memory (see Main.java), so we can still explain low-level pointer
        arithmetic with MemoryRead64()/MemoryWrite64(), etc.

    In C:
        // assume sizeof(long) == 8, ...
        typedef char  MM_INT_8;      -->  byte  in Java
        typedef short MM_INT_16;     -->  short in Java
        typedef int   MM_INT_32;     -->  int   in Java
        typedef long  MM_INT_64;     -->  long  in Java
 *******************************************************************************************/
public final class MemoryRW {
    private MemoryRW() {}

    // A fake base address of the emulated memory (only for making addresses look realistic)
    public static final long MEMORY_BASE = 0x4000L;
    // the size of the emulated memory in bytes
    public static final int MEMORY_SIZE = 4096;

    // the emulated memory
    private static final ByteBuffer MEMORY =
            ByteBuffer.allocate(MEMORY_SIZE).order(ByteOrder.LITTLE_ENDIAN);

    // convert an (emulated) address into an index of the ByteBuffer
    private static int index(long address) {
        long idx = address - MEMORY_BASE;
        if (idx < 0 || idx >= MEMORY_SIZE) {
            // In C, this would be undefined behaviour (e.g., a segmentation fault)
            throw new IllegalArgumentException(String.format("Segmentation fault: 0x%x", address));
        }
        return (int) idx;
    }

    // read one byte (8 bits) from the memory block at the specified address
    public static byte MemoryRead8(long address) {
        return MEMORY.get(index(address));
    }

    // read two bytes (16 bits) from the memory block at the specified address
    public static short MemoryRead16(long address) {
        return MEMORY.getShort(index(address));
    }

    // read four byte (32 bits) from the memory block at the specified address
    public static int MemoryRead32(long address) {
        return MEMORY.getInt(index(address));
    }

    // read eight byte (64 bits) from the memory block at the specified address
    public static long MemoryRead64(long address) {
        return MEMORY.getLong(index(address));
    }

    // read a double (64 bits) from the memory block at the specified address
    public static double MemoryReadDouble(long address) {
        return MEMORY.getDouble(index(address));
    }

    // write the 8-bit data to the memory block at the specified address
    public static void MemoryWrite8(long address, byte val) {
        MEMORY.put(index(address), val);
    }

    // write the 16-bit data to the memory block at the specified address
    public static void MemoryWrite16(long address, short val) {
        MEMORY.putShort(index(address), val);
    }

    // write the 32-bit data to the memory block at the specified address
    public static void MemoryWrite32(long address, int val) {
        MEMORY.putInt(index(address), val);
    }

    // write the 64-bit data to the memory block at the specified address
    public static void MemoryWrite64(long address, long val) {
        MEMORY.putLong(index(address), val);
    }

    // write a double (64 bits) to the memory block at the specified address
    public static void MemoryWriteDouble(long address, double val) {
        MEMORY.putDouble(index(address), val);
    }
}
