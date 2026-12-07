public class Main {
    public static void main(String[] args) {
        // create a sub-directory 'images' (if it is not present) in the current directory
        Stack.system("mkdir -p images");
        // remove the *.dot and *.png files in the directory 'images'
        Stack.system("rm -f images/*.dot images/*.png");

        long x = 20249024;

        Int2Str.PrintInteger(x, 10);
        Int2Str.PrintInteger(x, 16);
        //Int2Str.PrintInteger(x, 8);
        //Int2Str.PrintInteger(x, 2);
    }
}
