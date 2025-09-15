package legecy.panda.server;

import java.io.BufferedReader;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;
import java.util.StringTokenizer;
import java.io.File;
import java.io.FileInputStream;

public class ServerHandler implements Runnable
{
  private Socket socket;
  private OutputStream os;
  private InputStream is;
  private BufferedReader in;
  private PrintWriter out;
  private DataInputStream dis;
  private DataOutputStream dos;
  private static final String dir = "../data/server/";

  public ServerHandler(Socket socket)
  {
    this.socket = socket;
    try
    {
      this.os = this.socket.getOutputStream();
      this.is = this.socket.getInputStream();
      this.in = new BufferedReader(new InputStreamReader(this.is));
      this.out = new PrintWriter(this.os, true);
      this.dis = new DataInputStream(this.is);
      this.dos = new DataOutputStream(this.os);

    }catch(IOException ex)
    {
      ex.printStackTrace();
    }

  }

  @Override
  public void run()
  {
    try
    {
      String message = "";

      while((message = in.readLine()) != null)
      {
        try
        {
          processCommand(message.trim());
        }catch(IOException ex)
        {
          out.println("ERROR: " + ex.getMessage());
        }
      }
    }catch(IOException ex)
    {
      ex.printStackTrace();
    }finally
    {
      closeConnetion();
    }
  }

  public void closeConnetion()
  {
    try
    {
      if(this.socket != null && !this.socket.isClosed()) this.socket.close();
    }catch(IOException ex)
    {
      ex.printStackTrace();
    }
  }

  private void processCommand(String msg) throws IOException
  {
    StringTokenizer tokens = new StringTokenizer(msg);

    String command = tokens.nextToken().toUpperCase();

    switch(command)
    {
      case "LIST":
        handleListCommand();
        break;

      case "UP":
        String strID = tokens.nextToken();
        String strFileName = tokens.nextToken();
        int intSize = Integer.parseInt(tokens.nextToken());
        handleUploadCommand(strID, strFileName, intSize);
        break;

      case "DOWN":
        handleDownloadCommand(tokens.nextToken());
        break;
      
      default:
        out.println("ERROR: Unknown command: " + command);
    }
  }

  private void handleListCommand()
  {
    try
    {
      String list = loadImgList();
      out.println(list);
    }catch(Exception ex)
    {
      out.println(ex.getMessage());
    }
  }

  private void handleDownloadCommand(String fileId)
  {
    try
    {
      String fileName = getFileNameFromID(fileId);
      if(fileName.isEmpty())
      {
        out.println("ERROR: File ID not found");
        return;
      }

      File fileHandle = new File(dir + fileName);
      if(!fileHandle.exists() || !fileHandle.isFile())
      {
        out.println("ERROR: File not found");
        return;
      }

      out.println(fileHandle.length());

      try(FileInputStream fis = new FileInputStream(fileHandle))
      {
        byte[] buffer = new byte[1024];
        int n = 0;

        while((n = fis.read(buffer)) > 0)
        {
          dos.write(buffer, 0, n);
          dos.flush();
        }
      }
    }catch(Exception ex)
    {
      out.println(ex.getMessage());
    }
  }

  private void handleUploadCommand(String id, String filename, int size)
  {
    try
    {
      String fileName = filename;
      File fileHandle = new File(dir + fileName);

      FileOutputStream fos = new FileOutputStream(fileHandle);
      byte[] buffer = new byte[1024];
      int n = 0;
      int total = 0;

      while(total < size)
      {
        n = dis.read(buffer);
        if(n == -1) break;
        fos.write(buffer, 0, n);
        total += n;
      }

      fos.close();
    }catch(Exception ex)
    {
      out.println(ex.getMessage());
    }
  }

  private String loadImgList()
  {
    StringBuilder tokens = new StringBuilder();

    try
    {
      Scanner sc = new Scanner(new File(dir + "ImgList.txt"));

      while(sc.hasNextLine())
      {
        tokens.append(sc.nextLine()).append("#");
      }

      sc.close();
    }catch(FileNotFoundException ex)
    {
      out.println(ex.getMessage());
    }

    return tokens.toString();
  }

  private String getFileNameFromID(String searchID)
  {
    String retr = "";

    File fileToReturn = new File("../data/server/ImgList.txt");

    try
    {
      Scanner sc = new Scanner(fileToReturn);
      
      while(sc.hasNextLine())
      {
        String line = sc.nextLine();
        StringTokenizer tokens = new StringTokenizer(line);

        String id = tokens.nextToken();
        String fName = tokens.nextToken();

        if(id.equals(searchID))
        { 
          retr = fName;
        }
      }
      sc.close();
    }catch(FileNotFoundException ex)
    {
      out.println(ex.getMessage());
    }

    return retr;
  }
}
