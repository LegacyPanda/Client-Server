package legecy.panda.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class Server 
{
  private ServerSocket server;
  private boolean running = false;

  public Server(int port)
  {
    try
    {
      this.server = new ServerSocket(port);
      this.running = true;
    }catch(IOException ex)
    {
      running = false;
      ex.printStackTrace();
    }
  }

  public void start()
  {
    try
    {
      while (running) 
      {
        Socket socket = server.accept();
        ServerHandler handler = new ServerHandler(socket);
        Thread thread = new Thread(handler);
        thread.start();
      }
    }catch(IOException ex)
    {
      running = false;
      ex.printStackTrace();
    }
  }

  public static void main(String[] args)
  {
    Server server = new Server(5432);
    server.start();
  }
} 
