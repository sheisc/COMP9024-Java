/* ***************************************************************************************
                How to access memory in C   (Java port)

    1.  Types in C

            Primary Types:  
                        char, short, int, long, double, float, ...

            Aggregate Types:  
                        array, struct
                        
            Pointer Types:
                        T *,  where T is a primary/aggregate/pointer type

                        Examples:
                            char *, int *, struct Date *, char **, 


        We don't discuss function pointer in this program.

    2.   Access memory via variable names (for accessing global/local variables)

         For simplicity, we only take global variables as an example in this program.
         But global/local memory areas can be accessed similarly via variable names.
         

    3.   Access memory via pointer variables (for accessing global/local/heap variables)
         
         The object allocated on heap (via malloc()) does not have any name.
         But the pointer variable 'ptr', which points to the heap object, has a name.
         
         void test(void) {
            int *ptr = (int *) malloc(sizeof(int));
            ...
         }

         
         Memory Layout:

                        --------------
         ptr ------>     heap object
                        --------------
                           int

        Again, we only access the global memory area via pointer variables in this program.
        But global/local/heap memory areas can be accessed similarly via pointer variables.

    4.   Low-level pointer arithmetic via MemoryRead64() and MemoryWrite64()

         Low-level pointer arithmetic is essentially integer arithmetic,  
         with the challenge lying in the type of the pointer (T *)    
         and the size of T, determined by sizeof(T). 
                           
    5.  Tested on a 64-bit system (Intel x86_64).


    ===================================  Java port  ===================================

    Java has no pointers, no '&' (address operator), no sizeof and no offsetof.
    To keep this lesson about memory, the global variables of the C version
    (cVar, sVar, iVar, lVar, dfVar, pCharVar, ..., arr, date, pArr, pDate) are placed in an
    EMULATED memory (a little-endian java.nio.ByteBuffer, see MemoryRW.java).

      - "&cVar" becomes the constant ADDR_cVar (an emulated address, a long).
      - Accessing a variable by its name, e.g., "cVar", becomes the helper cVar(),
        which reads the emulated memory at ADDR_cVar.
      - A pointer variable (e.g., pCharVar) is an 8-byte value in the emulated memory
        holding the emulated address of the object it points to.
      - sizeof(T) / offsetof(struct Date, field) are written as constants with the values
        they have on x86_64 (sizeof(int) == 4, sizeof(long) == 8, sizeof(char *) == 8).

                                                                    COMP9024

 ******************************************************************************************/

import static java.lang.System.out;

public class Main {

    static final int N = 4;

    /* ************************************************************
     sizeof() and offsetof() on a 64-bit system (Intel x86_64)
     *************************************************************/
    static final int SIZEOF_CHAR = 1;
    static final int SIZEOF_SHORT = 2;
    static final int SIZEOF_INT = 4;
    static final int SIZEOF_LONG = 8;
    static final int SIZEOF_DOUBLE = 8;
    static final int SIZEOF_POINTER = 8;

    /*
                struct

    We assume: sizeof(int) == 4,  sizeof(long) == 8

     ------------------------
     FieldName  FieldOffset  
     ------------------------
     day         0           
     month       4           
     year        8           
     ------------------------
       struct Date

        struct Date {
            int day;
            int month;
            long year;
        };
     */
    static final long OFFSETOF_DATE_DAY = 0;      // offsetof(struct Date, day)
    static final long OFFSETOF_DATE_MONTH = 4;    // offsetof(struct Date, month)
    static final long OFFSETOF_DATE_YEAR = 8;     // offsetof(struct Date, year)
    static final int SIZEOF_DATE = 16;            // sizeof(struct Date)

    /* ************************************************************
     The (emulated) addresses of the global variables,
     i.e., &cVar, &sVar, ..., laid out like a C compiler would do (with alignment).
     *************************************************************/
    static final long ADDR_cVar = MemoryRW.MEMORY_BASE + 0x10;               // char cVar
    static final long ADDR_sVar = ADDR_cVar + 2;                             // short sVar
    static final long ADDR_iVar = ADDR_sVar + SIZEOF_SHORT;                  // int iVar
    static final long ADDR_lVar = ADDR_iVar + SIZEOF_INT;                    // long lVar
    static final long ADDR_dfVar = ADDR_lVar + SIZEOF_LONG;                  // double dfVar
    static final long ADDR_pCharVar = ADDR_dfVar + SIZEOF_DOUBLE;            // char *pCharVar
    static final long ADDR_pShortVar = ADDR_pCharVar + SIZEOF_POINTER;       // short *pShortVar
    static final long ADDR_pIntVar = ADDR_pShortVar + SIZEOF_POINTER;        // int *pIntVar
    static final long ADDR_pLongVar = ADDR_pIntVar + SIZEOF_POINTER;         // long *pLongVar
    static final long ADDR_pDoubleVar = ADDR_pLongVar + SIZEOF_POINTER;      // double *pDoubleVar
    static final long ADDR_arr = ADDR_pDoubleVar + SIZEOF_POINTER;           // int arr[N]
    static final long ADDR_date = ADDR_arr + N * SIZEOF_INT;                 // struct Date date
    static final long ADDR_pArr = ADDR_date + SIZEOF_DATE;                   // int *pArr
    static final long ADDR_pDate = ADDR_pArr + SIZEOF_POINTER;               // struct Date *pDate

    /* ************************************************************
        Primary types: 
            char, short, int, long, double, float, ...
        Var: 
            variable

        char cVar = 'A';
        short sVar = 28;
        int iVar = 5;
        long lVar = 2024; 
        double dfVar = 3.14;
     *************************************************************/

    /*
        Pointer variables which point to primary types

        1. Pointer operator:

            In C, the asterisk operator, *, is used to declare and manipulate pointers. 

            It is also used as a multiplication operator in "30 * 40"

        2. Address operator:
        
            &:  the address operator in C.  
            It is denoted as the ampersand symbol, &.

            It is also used as a Bitwise AND operator in "2 & 4"

    Memory Layout:
                        ---------
        pCharVar ---->   'A'
                        ---------
                        char cVar

                        ----------
        pShortVar --->    28
                        ----------
                        short sVar

                        ---------
        pIntVar ----->    5
                        ---------
                        int iVar

                        ---------
        pLongVar ---->    2024
                        ---------
                        long lVar

                        ------------
        pDoubleVar -->    3.14
                        ------------
                        double dfVar

        char *pCharVar = &cVar;
        short *pShortVar = &sVar;
        int *pIntVar = &iVar;
        long *pLongVar = &lVar;
        double *pDoubleVar = &dfVar;
     */

    /* ************************************************************
    Aggregate types: 
        struct, array
     *************************************************************/
    /*
                        array 

        Let us start with one-dimensional arrays.

        #define N    4

        Memory Layout:
                --------------------------
                 Access Name     Value
                --------------------------
                 arr[3]           40
                 arr[2]           30
                 arr[1]           20
                 arr[0]           10
                ------------------------
                      int arr[4]

        int arr[N] = {10, 20, 30, 40};

        struct Date date = {28, 5, 2024};
     */

    /* ************************************************************
       We assume: sizeof(int) == 4,  sizeof(long) == 8
       
       Memory Layout:
                        -------------
                          arr[3]   
                          arr[2]
                          arr[1]
        pArr -------->    arr[0]  
                        -------------
                         int arr[4]


                        --------------------------------
                        FieldName  FieldOffset   Value
                        --------------------------------
       pDate ----->     day         0            28
                        month       4            5
                        year        8            2024
                        --------------------------------
                            struct Date date

        // pointer variables
        int *pArr = &arr[0];
        struct Date *pDate = &date;
     *************************************************************/

    // Initialize the global variables in the emulated memory
    // (In C, they are initialized by the compiler/loader in the data section.)
    static {
        MemoryRW.MemoryWrite8(ADDR_cVar, (byte) 'A');
        MemoryRW.MemoryWrite16(ADDR_sVar, (short) 28);
        MemoryRW.MemoryWrite32(ADDR_iVar, 5);
        MemoryRW.MemoryWrite64(ADDR_lVar, 2024L);
        MemoryRW.MemoryWriteDouble(ADDR_dfVar, 3.14);

        MemoryRW.MemoryWrite64(ADDR_pCharVar, ADDR_cVar);
        MemoryRW.MemoryWrite64(ADDR_pShortVar, ADDR_sVar);
        MemoryRW.MemoryWrite64(ADDR_pIntVar, ADDR_iVar);
        MemoryRW.MemoryWrite64(ADDR_pLongVar, ADDR_lVar);
        MemoryRW.MemoryWrite64(ADDR_pDoubleVar, ADDR_dfVar);

        int[] init = {10, 20, 30, 40};
        for (int i = 0; i < N; i++) {
            MemoryRW.MemoryWrite32(ADDR_arr + (long) i * SIZEOF_INT, init[i]);
        }
        MemoryRW.MemoryWrite32(ADDR_date + OFFSETOF_DATE_DAY, 28);
        MemoryRW.MemoryWrite32(ADDR_date + OFFSETOF_DATE_MONTH, 5);
        MemoryRW.MemoryWrite64(ADDR_date + OFFSETOF_DATE_YEAR, 2024L);

        MemoryRW.MemoryWrite64(ADDR_pArr, ADDR_arr);
        MemoryRW.MemoryWrite64(ADDR_pDate, ADDR_date);
    }

    /* ************************************************************
     Access by variable names: the compiler knows the address of each variable.
     *************************************************************/
    static char cVar() { return (char) MemoryRW.MemoryRead8(ADDR_cVar); }
    static short sVar() { return MemoryRW.MemoryRead16(ADDR_sVar); }
    static int iVar() { return MemoryRW.MemoryRead32(ADDR_iVar); }
    static long lVar() { return MemoryRW.MemoryRead64(ADDR_lVar); }
    static double dfVar() { return MemoryRW.MemoryReadDouble(ADDR_dfVar); }
    // arr[i]
    static int arr(int i) { return MemoryRW.MemoryRead32(ADDR_arr + (long) i * SIZEOF_INT); }
    // date.day, date.month, date.year
    static int dateDay() { return MemoryRW.MemoryRead32(ADDR_date + OFFSETOF_DATE_DAY); }
    static int dateMonth() { return MemoryRW.MemoryRead32(ADDR_date + OFFSETOF_DATE_MONTH); }
    static long dateYear() { return MemoryRW.MemoryRead64(ADDR_date + OFFSETOF_DATE_YEAR); }

    // the values of the pointer variables (i.e., the addresses they hold)
    static long pCharVar() { return MemoryRW.MemoryRead64(ADDR_pCharVar); }
    static long pShortVar() { return MemoryRW.MemoryRead64(ADDR_pShortVar); }
    static long pIntVar() { return MemoryRW.MemoryRead64(ADDR_pIntVar); }
    static long pLongVar() { return MemoryRW.MemoryRead64(ADDR_pLongVar); }
    static long pDoubleVar() { return MemoryRW.MemoryRead64(ADDR_pDoubleVar); }
    static long pArr() { return MemoryRW.MemoryRead64(ADDR_pArr); }
    static long pDate() { return MemoryRW.MemoryRead64(ADDR_pDate); }

    private static void AccessMemoryByVariableNames() {
        out.printf("\n\n*************** AccessMemoryByVariableNames() ***************\n\n\n");
        // access primary types
        out.printf("cVar == %c \n", cVar());
        out.printf("sVar == %d \n", sVar());
        out.printf("iVar == %d \n", iVar());
        out.printf("lVar == %d \n", lVar());
        out.printf("dfVar == %f \n\n", dfVar());

        // access an array
        int len = (N * SIZEOF_INT) / SIZEOF_INT;   // (sizeof(arr) / sizeof(arr[0]))
        for (int i = 0; i < len; i++) {
            out.printf("arr[%d] == %d\n", i, arr(i));
            // *(arr+i) is equivalent to arr[i], where arr is an array.
            // arr in "*(arr + i)" is treated as &arr[0]
            out.printf("*(arr + %d) == %d\n\n", i, MemoryRW.MemoryRead32(ADDR_arr + (long) i * SIZEOF_INT));
        }
        out.printf("\n");

        // access each field of the struct
        out.printf("date.day == %d \n", dateDay());
        out.printf("date.month == %d \n", dateMonth());
        out.printf("date.year == %d \n\n", dateYear());

        /*  (#if 0 in the C version; emulated addresses are printed with 0x%x instead of %p)
        out.printf("pCharVar == 0x%x, &cVar == 0x%x\n", pCharVar(), ADDR_cVar);
        out.printf("pShortVar == 0x%x, &sVar == 0x%x\n", pShortVar(), ADDR_sVar);
        out.printf("pIntVar == 0x%x,  &iVar == 0x%x\n", pIntVar(), ADDR_iVar);
        out.printf("pLongVar == 0x%x, &lVar == 0x%x\n", pLongVar(), ADDR_lVar);
        out.printf("pDoubleVar == 0x%x, &lVar == 0x%x\n", pDoubleVar(), ADDR_dfVar);
        out.printf("pArr == 0x%x, &arr[0] == 0x%x\n", pArr(), ADDR_arr);
        out.printf("pDate == 0x%x, &date == 0x%x\n\n", pDate(), ADDR_date);
        */

        out.printf("\n\n***** Low-level pointer arithmetic in accessing arr[i] and *(arr + i), where arr is an array *******\n\n\n");
        /*
          -----------
            arr[3]   
            arr[2]
            arr[1]
            arr[0]
          -----------
           int arr[4]    
         */
        long addrOfArr = ADDR_arr;    // (MM_INT_64) &arr[0]
        // arr[0]
        int value = MemoryRW.MemoryRead32(addrOfArr);
        out.printf("MM_INT_64 addrOfArr = (MM_INT_64) &arr[0];\n");
        out.printf("MM_INT_32 value = MemoryRead32(addrOfArr);\n");
        out.printf("value == arr[0] == %d\n", value);

        //
        out.printf("\n\n***** Low-level pointer arithmetic in accessing date.day, date.month, and date.year *******\n\n\n");

        long addrOfDate = ADDR_date;  // (MM_INT_64)(&date)
        out.printf("MM_INT_64 addrOfDate = (MM_INT_64)(&date);\n\n");

        long offset;
        // date.day is at offset 0
        offset = OFFSETOF_DATE_DAY;
        // addrOfDate + 0
        int day = MemoryRW.MemoryRead32(addrOfDate + offset);
        out.printf("date.day: MemoryRead32(addrOfDate + %d) == %d \n", offset, day);
        // addrOfDate + 4
        offset = OFFSETOF_DATE_MONTH;
        int month = MemoryRW.MemoryRead32(addrOfDate + offset);
        out.printf("date.month: MemoryRead32(addrOfDate + %d) == %d \n", offset, month);
        // addrOfDate + 8
        offset = OFFSETOF_DATE_YEAR;
        long year = MemoryRW.MemoryRead64(addrOfDate + offset);
        out.printf("date.year: MemoryRead64(addrOfDate + %d) == %d \n", offset, year);
    }

    private static void AccessMemoryByPointerVariables() {
        out.printf("\n\n*************** AccessMemoryByPointerVariables() ***************\n\n\n");
        // access primary types  (*pCharVar: read the object that pCharVar points to)
        out.printf("cVar == *pCharVar == %c \n", (char) MemoryRW.MemoryRead8(pCharVar()));
        out.printf("sVar == *pShortVar == %d \n", MemoryRW.MemoryRead16(pShortVar()));
        out.printf("iVar == *pIntVar == %d \n", MemoryRW.MemoryRead32(pIntVar()));
        out.printf("lVar == *pLongVar == %d \n", MemoryRW.MemoryRead64(pLongVar()));
        out.printf("dfVar == *pDoubleVar == %f \n\n", MemoryRW.MemoryReadDouble(pDoubleVar()));

        // access an array
        for (int i = 0; i < N; i++) {
            // pArr[i] is equivalent to *(pArr + i), where pArr is a pointer variable.
            // (pArr + i) means (the value of pArr) + i * sizeof(int)
            out.printf("pArr[%d] == %d\n", i, MemoryRW.MemoryRead32(pArr() + (long) i * SIZEOF_INT));
            out.printf("*(pArr + %d) == %d\n\n", i, MemoryRW.MemoryRead32(pArr() + (long) i * SIZEOF_INT));
        }
        out.printf("\n");

        // access each field of the struct
        out.printf("pDate->day == %d \n", MemoryRW.MemoryRead32(pDate() + OFFSETOF_DATE_DAY));
        out.printf("pDate->month == %d \n", MemoryRW.MemoryRead32(pDate() + OFFSETOF_DATE_MONTH));
        out.printf("pDate->year == %d \n\n", MemoryRW.MemoryRead64(pDate() + OFFSETOF_DATE_YEAR));

        out.printf("\n\n***** Low-level pointer arithmetic in accessing *(pArr + i) and pArr[i], where pArr is a pointer variable *******\n\n\n");
        /*
                        -----------
                          arr[3]   
                          arr[2]
                          arr[1]
        pArr -------->    arr[0]
                        -----------
                         int arr[4]    
         */
        long addrOfpArr = ADDR_pArr;  // (MM_INT_64) (&pArr)
        // Read the value of 'pArr', i.e., the address of 'arr'
        long addrOfArr = MemoryRW.MemoryRead64(addrOfpArr);
        // arr[0]
        int value = MemoryRW.MemoryRead32(addrOfArr);
        out.printf("MM_INT_64 addrOfpArr = (MM_INT_64) (&pArr);\n");
        out.printf("MM_INT_64 addrOfArr = MemoryRead64(addrOfpArr);\n");
        out.printf("MM_INT_32 value = MemoryRead32(addrOfArr);\n");
        out.printf("value == arr[0] == %d\n", value);


        out.printf("\n\n***** Low-level pointer arithmetic in accessing pDate->day, pDate->month and pDate->year *******\n\n\n");
        /*
                             --------
                pDate ---->   day
                              month
                              year
                             --------
                         struct Date date;
         */
        long addrOfpDate = ADDR_pDate;  // (MM_INT_64) (&pDate)
        // Read the value of pDate from memory, i.e., the address of 'struct Date date'    
        long addrOfDate = MemoryRW.MemoryRead64(addrOfpDate);
        out.printf("MM_INT_64 addrOfpDate = (MM_INT_64) (&pDate);\n");
        out.printf("MM_INT_64 addrOfDate = MemoryRead64(addrOfpDate);\n\n");

        long offset;
        // date.day is at offset 0
        offset = OFFSETOF_DATE_DAY;
        // addrOfDate + 0
        int day = MemoryRW.MemoryRead32(addrOfDate + offset);
        out.printf("pDate->day: MemoryRead32(addrOfDate + %d) == %d \n", offset, day);
        // addrOfDate + 4
        offset = OFFSETOF_DATE_MONTH;
        int month = MemoryRW.MemoryRead32(addrOfDate + offset);
        out.printf("pDate->month: MemoryRead32(addrOfDate + %d) == %d \n", offset, month);
        // addrOfDate + 8
        offset = OFFSETOF_DATE_YEAR;
        long year = MemoryRW.MemoryRead64(addrOfDate + offset);
        out.printf("pDate->year: MemoryRead64(addrOfDate + %d) == %d \n", offset, year);
    }

    /*
     * Emulated C strings: a sequence of bytes in the emulated memory, terminated by '\0'.
     */
    // the emulated address of the string literal "Hello 9024" (read-only data in C)
    static final long ADDR_STR_LITERAL = MemoryRW.MEMORY_BASE + 0x200;
    // the emulated addresses of the local arrays charBuf1[] and charBuf2[] (on the stack in C)
    static final long ADDR_charBuf1 = MemoryRW.MEMORY_BASE + 0x300;
    static final long ADDR_charBuf2 = MemoryRW.MEMORY_BASE + 0x320;

    // copy the characters (and the terminating '\0') into the emulated memory
    private static void storeCString(long addr, char[] chars) {
        for (int i = 0; i < chars.length; i++) {
            MemoryRW.MemoryWrite8(addr + i, (byte) chars[i]);
        }
    }

    // strlen(): count the characters before '\0'
    private static long strlen(long str) {
        long len = 0;
        while (MemoryRW.MemoryRead8(str + len) != 0) {
            len++;
        }
        return len;
    }

    // build a Java String from a C string (for printf("%s", str))
    private static String cstr(long str) {
        StringBuilder sb = new StringBuilder();
        for (long p = str; MemoryRW.MemoryRead8(p) != 0; p++) {
            sb.append((char) MemoryRW.MemoryRead8(p));
        }
        return sb.toString();
    }

    private static void TestCString() {
        out.printf("\n\n*************** TestCString() ***************\n\n\n");
        /*
        In C, strings (character arrays) are terminated by null character '\0' character with value zero. 

        https://www.asciitable.com/
        In ASCII, the NUL control code has value 0 (0x00) 
        */
        storeCString(ADDR_STR_LITERAL, "Hello 9024\0".toCharArray());
        // str is a pointer, which points to the first character of "Hello 9024"
        long str = ADDR_STR_LITERAL;     // char *str = "Hello 9024";
        // visit each character in "Hello 9024"
        long cptr = str;
        while (MemoryRW.MemoryRead8(cptr) != 0) {
            out.printf("%c", (char) MemoryRW.MemoryRead8(cptr));
            cptr++;
        }
        out.printf("\n");
        // sizeof(str) is the size of a pointer (8 bytes on a 64-bit system)
        out.printf("\"%s\", sizeof(str) == %d, strlen(str) == %d \n",
                cstr(str), SIZEOF_POINTER, strlen(str));

        // character arrays
        // char charBuf1[] = "CSE@UNSW";
        storeCString(ADDR_charBuf1, "CSE@UNSW\0".toCharArray());
        // char charBuf2[] = {'C', 'S', 'E', '@', 'U', 'N', 'S', 'W', '\0'};
        char[] charBuf2 = {'C', 'S', 'E', '@', 'U', 'N', 'S', 'W', '\0'};
        storeCString(ADDR_charBuf2, charBuf2);
        // sizeof(charBuf1) == sizeof(charBuf2) == 9 (including the '\0')
        int sizeofCharBuf1 = "CSE@UNSW".length() + 1;
        int sizeofCharBuf2 = charBuf2.length * SIZEOF_CHAR;
        out.printf("%s, sizeof(charBuf1) == %d, strlen(charBuf1) == %d \n",
                cstr(ADDR_charBuf1), sizeofCharBuf1, strlen(ADDR_charBuf1));
        out.printf("%s, sizeof(charBuf2) == %d, strlen(charBuf2) == %d  \n\n",
                cstr(ADDR_charBuf2), sizeofCharBuf2, strlen(ADDR_charBuf2));
    }

    private static void TestMemoryWrite() {
        out.printf("\n\n*************** TestMemoryWrite(): only for explaining low-level pointer arithmetic ***************\n\n\n");
        long addr;

        addr = ADDR_cVar;     // (MM_INT_64) &cVar
        MemoryRW.MemoryWrite8(addr, (byte) 'B');
        out.printf("cVar = %c\n", cVar());

        addr = ADDR_sVar;     // (MM_INT_64) &sVar
        MemoryRW.MemoryWrite16(addr, (short) 29);
        out.printf("sVar = %d\n", sVar());

        addr = ADDR_iVar;     // (MM_INT_64) &iVar
        MemoryRW.MemoryWrite32(addr, 6);
        out.printf("iVar = %d\n", iVar());

        addr = ADDR_lVar;     // (MM_INT_64) &lVar
        MemoryRW.MemoryWrite64(addr, 2025);
        out.printf("lVar = %d\n", lVar());
    }

    public static void main(String[] args) {
        out.printf("Hello World\n");

        AccessMemoryByVariableNames();
        AccessMemoryByPointerVariables();
        TestMemoryWrite();
        TestCString();
    }
}
