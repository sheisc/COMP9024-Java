/* *******************************************************************************
            How to Use  (Java port of WebServer.c)

    1.
        SimpleWebServer$ make

        SimpleWebServer$ ./main

        (Java-only extension: ./main <port>, e.g., ./main 18080; the default port is 8080)
    
    2.  Use nc as the client

        $ echo -e "GET / HTTP/1.1\r\nConnection: close\r\n\r\n" | nc localhost 8080

        HTTP/1.1 200 OK
        Server: Apache
        Connection: close
        Content-Type: text/html
        Content-Length: 134

        <html>
        <head>
        <meta http-equiv="refresh" content="1"></head>
        <body>
        <h1> Hello. Your ticket number is 00000015. </h1>
        </body>
        </html>


    3.  Open a browser as the client 

        http://localhost:8080

    Java notes:
        socket()/bind()/listen()/accept()  -->  java.net.ServerSocket
        pthread_create()/pthread_join()    -->  java.lang.Thread start()/join()
        pthread_self()                     -->  Thread.currentThread()
        pthread_mutex_t                    -->  java.util.concurrent.locks.ReentrantLock

                                                            COMP9024

 ***********************************************************************************/

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.locks.ReentrantLock;

public final class WebServer {
    private WebServer() {}

    static final int SERVER_PORT = 8080;
    //static final int MAX_PENDING = 10;
    static final int BUFFER_SIZE = 1024;
    // SOMAXCONN on Linux
    static final int SOMAXCONN = 4096;

    // mutual exclusive
    private static final ReentrantLock counterMutex = new ReentrantLock();
    // ticket counter
    private static long counter = 0;

    // mutual exclusive
    private static final ReentrantLock stackMutex = new ReentrantLock();

    static Stack<Thread> pStack;

    private static void write(OutputStream out, String s) throws IOException {
        out.write(s.getBytes(StandardCharsets.US_ASCII));
    }

    private static void write_one_line(OutputStream client_sock, String msg) throws IOException {
        write(client_sock, msg);
        write(client_sock, "\r\n");
    }

    // perror(msg) + exit(-1)
    private static void do_error(String msg, Exception e) {
        System.err.printf("%s: %s\n", msg, e.getMessage());
        if (pStack != null) {
            Stack.ReleaseStack(pStack);
        }
        System.exit(-1);
    }

    static final int CONTENT_LENGTH_HEADER = 128;

    /*
        Chrome will send two HTTP requests:
        
        Favorite icon 

            GET /favicon.ico HTTP/1.1

        Default URL

            GET / HTTP/1.1

        We only handle the default URL in this simple web server.
     */
    private static void run(Socket client) {
        String defaultRequest = "GET / HTTP/1.1";
        String inputBuf = "";

        try (Socket s = client) {
            InputStream in = s.getInputStream();
            OutputStream client_sock = s.getOutputStream();

            byte[] buf = new byte[BUFFER_SIZE];
            int n = in.read(buf, 0, BUFFER_SIZE);
            if (n > 0) {
                inputBuf = new String(buf, 0, n, StandardCharsets.ISO_8859_1);
            }
            boolean isDefaultURL = false;
            if (inputBuf.startsWith(defaultRequest)) {
                isDefaultURL = true;
            }

            long ticketNum = 0;

            // 1. HTTP response line
            if (isDefaultURL) {
                write_one_line(client_sock, "HTTP/1.1 200 OK");
                counterMutex.lock();
                try {
                    counter++;
                    ticketNum = counter;
                } finally {
                    counterMutex.unlock();
                }
            } else {
                write_one_line(client_sock, "HTTP/1.1 404 Not Found");
            }

            // 2. HTTP response headers
            write_one_line(client_sock, "Server: Apache");
            write_one_line(client_sock, "Connection: close");
            write_one_line(client_sock, "Content-Type: text/html");
            String responseBuf;
            if (isDefaultURL) {
                responseBuf = String.format("<html>\n"
                        + "<head>\n"
                        + "<meta http-equiv=\"refresh\" content=\"1\">"
                        + "</head>\n"
                        + "<body>\n"
                        + "<h1> Hello. Your ticket number is %08d. </h1>\n"
                        + "</body>\n"
                        + "</html>\n", ticketNum);
            } else {
                responseBuf = "<html>\n"
                        + "<head>\n"
                        + "</head>\n"
                        + "<body>\n"
                        + "<h1> 404 Not Found </h1>\n"
                        + "</body>\n"
                        + "</html>\n";
            }
            String lengthHeader = String.format("Content-Length: %d", responseBuf.length());
            write_one_line(client_sock, lengthHeader);
            write(client_sock, "\r\n");

            // 3. HTTP response body
            write_one_line(client_sock, responseBuf);
            client_sock.flush();
            // close the socket (by try-with-resources)
        } catch (IOException e) {
            // like the C version (which ignores SIGPIPE and the return values of write()), ignore it
        }

        Thread tid = Thread.currentThread();

        stackMutex.lock();
        try {
            /*
            // Output the HTTP request from the browser
            System.out.printf("%s\n", inputBuf);
            */
            Stack.StackPush(pStack, tid);
        } finally {
            stackMutex.unlock();
        }
    }

    public static void main(String[] args) {
        int port = SERVER_PORT;
        if (args.length > 0) {
            port = Integer.parseInt(args[0]);
        }

        // create a data stack to store the threads that have finished
        pStack = Stack.CreateStack();

        ServerSocket serv_sock = null;
        try {
            serv_sock = new ServerSocket();
        } catch (IOException e) {
            do_error("socket() failed", e);
        }
        assert serv_sock != null;

        /*
        SO_REUSEADDR

            https://stackoverflow.com/questions/3229860/what-is-the-meaning-of-so-reuseaddr-setsockopt-option-linux
         */
        try {
            serv_sock.setReuseAddress(true);
        } catch (IOException e) {
            do_error("setsockopt() failed", e);
        }

        // bind() + listen() (INADDR_ANY)
        try {
            serv_sock.bind(new InetSocketAddress(port), SOMAXCONN);
        } catch (IOException e) {
            do_error("bind() failed", e);
        }

        while (true) {
            Socket client_sock;
            try {
                client_sock = serv_sock.accept();
            } catch (IOException e) {
                System.err.printf("accept() failed: %s\n", e.getMessage());
                continue;
            }
            // Handle the HTTP request in a worker thread
            Thread worker = new Thread(() -> run(client_sock));
            worker.start();
            // call join() to do some clean-up operations for the threads that have finished
            stackMutex.lock();
            try {
                while (!Stack.StackIsEmpty(pStack)) {
                    Thread tid = Stack.StackPop(pStack);
                    try {
                        tid.join();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
                /*
                System.out.printf("Hello: %s/%d\n",
                        client_sock.getInetAddress().getHostAddress(), client_sock.getPort());
                */
            } finally {
                stackMutex.unlock();
            }
        }
    }
}
