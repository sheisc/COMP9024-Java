/**
 * Java port of main.c
 */
public class Main {

    public static void main(String[] args) {
        // create a sub-directory 'images' (if it is not present) in the current directory
        Huffman.system("mkdir -p images");
        // remove the *.dot and *.png files in the directory 'images'
        Huffman.system("rm -f images/*.dot images/*.png");

        String text = "Data Structures";
        System.out.printf("Original text: %s\n", text);

        Huffman pHuffmanInfo = Huffman.createHuffmanInfoFromText(text);
        String encodedText = Huffman.huffmanEncode(pHuffmanInfo, text);
        System.out.printf("Encoded: %s\n", encodedText);

        String decodedText = Huffman.huffmanDecode(pHuffmanInfo, encodedText);
        System.out.printf("Decoded: %s\n", decodedText);

        Huffman.releaseHuffmanInfo(pHuffmanInfo);
    }
}
