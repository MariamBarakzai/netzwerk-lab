package at.htlwienwest;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;

public final class EchoServer {
    private static final int PORT = 4445;
    private static Thread serverThread;

    @BeforeAll
    static void startServer() throws Exception {
        EchoServer server = new EchoServer(PORT);
        serverThread = new Thread(() -> {
            try {
                server.start();
            }catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
        serverThread.setDaemon(true);
        serverThread.start();
    }

    @AfterAll
    static void stopServer() throws Exception {
        try (DatagramSocket socket = new DatagramSocket()) {
            byte[] data = "end".getBytes(StandardCharsets.UTF_8);
            socket.send(new DatagramPacket(data, data.length,
                    InetAddress.getLoopbackAddress(), PORT));
        }
        serverThread.join(2000);
        assertFalse(serverThread.isAlive());
    }
    private String sendAndReceive(String message) throws IOException{
        try (DatagramSocket socket = new DatagramSocket()){
            socket.setSoTimeout(2000);

            byte[] data = message.getBytes(StandardCharsets.UTF_8);
            socket.send(new DatagramPacket(data, data.length,
                    InetAddress.getLoopbackAddress(), PORT));

            byte[] buf = new byte[4096];
            DatagramPacket response = new DatagramPacket(buf, buf.length);
            socket.receive(response);

            return new String(response.getData(), 0, response.getLength(),
                    StandardCharsets.UTF_8);
        }
    }
    @Test
    void echoHelloWorld() throws IOException{
        assertEquals("Helloo world.", sendAndReceive("Hello world"));
    }
    @Test
    void echoUmlauts() throws IOException {
        assertEquals("Grüße aus Wien", sendAndReceive("Grüße aus Wien"));
    }
    @Test
    void tooLongMessageIsCutOff() throws IOException {
        String longMessage = "a".repeat(300);
        String answer = sendAndReceive(longMessage);
        assertEquals(256, answer.length());
    }
}

