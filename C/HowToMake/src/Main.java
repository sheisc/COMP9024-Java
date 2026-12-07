/*
    Java port of main.c.

    In C, main.c includes the header files "myadd.h", "mysub.h" and "main.h"
    to get the declarations of add() and sub().

    Java has no header files (and no #include). Classes in the same package
    (here, the default package) can use each other directly, e.g., MyAdd.add().
    javac finds MyAdd.java and MySub.java via '-sourcepath src' (see Makefile).
 */
public class Main {
    //int main(int argc, char **argv, char **env) {
    //int main(int argc, char **argv) {
    //int main(int argc) {
    public static void main(String[] args) {
        int a = 9000;
        int b = 24;
        System.out.printf("Hello COMP9024\n");
        System.out.printf("add(%d, %d) = %d\n", a, b, MyAdd.add(a, b));
        System.out.printf("sub(%d, %d) = %d\n", a, b, MySub.sub(a, b));
    }
}
