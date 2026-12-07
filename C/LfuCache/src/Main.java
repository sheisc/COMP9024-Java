// Java port of main.c
public class Main {
    static final int INFO_STR_LEN = 1024;

    private static String info;

    public static void main(String[] args) {
        long n = 4;
        // put()
        LfuCache cache = LfuCache.CreateLfuCache(n);
        for (long i = 1; i <= n; i++) {
            LfuCache.LfuCachePut(cache, i, i * 10);
            info = String.format("put(%d, %d)", i, i * 10);
            LfuCache.PrintLfuCache(cache, info);
        }
        // get(), repeat twice
        long[] value = {0};
        for (long repeat = 1; repeat < 2; repeat++) {
            for (long i = 1; i <= n; i++) {
                boolean found = LfuCache.LfuCacheGet(cache, i, value);
                info = String.format("get(%d)", i);
                LfuCache.PrintLfuCache(cache, info);
                if (found) {
                    System.out.printf("<%d, %d>\n", i, value[0]);
                }
            }
        }
        // put new keys
        for (long i = n + 1; i <= 2 * n; i++) {
            LfuCache.LfuCachePut(cache, i, i * 10);
            info = String.format("put(%d, %d)", i, i * 10);
            LfuCache.PrintLfuCache(cache, info);
        }
        LfuCache.ReleaseLfuCache(cache);
    }
}
