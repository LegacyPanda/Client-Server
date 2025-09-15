package legecy.panda.client;

import java.io.BufferedReader;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.io.InputStreamReader;
import java.net.Socket;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;

import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.image.Image;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.Label;
import javafx.geometry.Pos;
import javafx.stage.FileChooser;

import java.util.StringTokenizer;

public class ClientHandler extends GridPane
{
  // Variables to allows connections to be possible
  private Stage stage;
  private PrintWriter out;
  private BufferedReader in;
  private DataInputStream dis;
  private DataOutputStream dos;
  private InputStream is;
  private OutputStream os;
  private Socket socket;

  // Variables for the GUI
  private Button btnConnect, btnPull, btnDownload, btnUpload, btnDisplay, btnDisconnect;
  private TextField txfID;
  private TextArea txaResponse;
  private TextArea txaListArea;
  private Label lblID, lblList, lblResponse;
  private ImageView imgView;

  // Other variables to be used
  private String[] strListData;
  private String fileToGetName = "";

  public ClientHandler(Stage stage)
  {
    this.stage = stage;

    setUI();
    actions();
  }

  public void setUI()
  {
    setHgap(10);
    setVgap(10);
    setAlignment(Pos.CENTER);

    btnConnect = new Button("Connect");
    btnPull = new Button("Pull Files");
    btnDownload = new Button("Download");
    btnUpload = new Button("Upload");
    btnDisplay = new Button("Display");
    btnDisconnect = new Button("Disconnect");

    lblID = new Label("File ID to Retrieve");
    lblList = new Label("List: ");
    lblResponse = new Label("Server Response: ");

    txaResponse = new TextArea();
    txaResponse.setPrefHeight(50);

    txaListArea = new TextArea();
    txaListArea.setPrefHeight(50);

    txfID = new TextField();


    // Add elements to grid (column, row)
    add(btnConnect, 0, 0);
    add(btnPull, 1, 0);
    add(lblID, 0, 1);
    add(txfID, 1, 1);
    add(btnDownload, 2, 1);
    add(btnUpload, 3, 1);
    add(lblList, 0, 2);
    // add(Node child, int column, int row, int colspan, int rowspan)
    add(txaListArea, 0, 3, 4, 1);
    add(lblResponse, 0, 4);
    add(txaResponse, 0, 5, 4, 1);
    add(btnDisconnect, 0, 6);
  }

  public void actions()
  {
    btnConnect.setOnAction(e -> 
    {
      try
      {
        this.socket = new Socket("localhost", 5432);
        is = this.socket.getInputStream();
        os = this.socket.getOutputStream();
        this.out = new PrintWriter(os, true);
        this.in = new BufferedReader(new InputStreamReader(is));
        dos = new DataOutputStream(os);
        dis = new DataInputStream(is);

        if(this.socket != null && this.socket.isConnected() && !this.socket.isClosed()) 
        {
          txaResponse.appendText("Connected to server at " + socket.getInetAddress() + ":" + socket.getPort() + "\n");
        }
      }catch(IOException ex)
      {
         txaResponse.appendText("Failed to connect: " + ex.getMessage() + "\n");
        ex.printStackTrace();
      }
    });

    btnDisconnect.setOnAction(e ->
    {
      try
      {
        if(this.socket != null) this.socket.close();
        if(this.in != null) this.in.close();
        if(this.out != null) this.out.close();

        txfID.setText("Disconnected");
      }catch(IOException ex)
      {
        ex.printStackTrace();
        txfID.setText("Failed Disconnected");
      }
    });

    btnPull.setOnAction(e -> 
    {
      sendCommand(out, "LIST");
      String strServerResponse = "";

      strServerResponse = response(in);
      strListData = strServerResponse.split("#");

      for(int i = 0; i < strListData.length; i++)
      {
        txaListArea.appendText(strListData[i] + "\n");
      }
    });

    btnDisplay.setOnAction(e -> 
    {
      Image image = new Image("file:data/client/" + fileToGetName);
      imgView = new ImageView();
      imgView.setImage(image);
      add(imgView, 0, 7, 4, 3);  
    });

    btnDownload.setOnAction(e -> 
    {
      int intIDRetrieved = Integer.parseInt(txfID.getText());

      sendCommand(out, "DOWN " + intIDRetrieved);
      String strServerResponse = "";

      try
      {
        strServerResponse = in.readLine();
        int size = Integer.parseInt(strServerResponse);
        txaResponse.appendText("File Received Size: " + strServerResponse);

        for(String s : strListData)
        {
          StringTokenizer tokens = new StringTokenizer(s);
          String id = tokens.nextToken();
          String name = tokens.nextToken();

          if(id.equals(txfID.getText()))
          {
            fileToGetName = name;
          }

          File handle = new File("data/client/" + fileToGetName);

          FileOutputStream fos = new FileOutputStream(handle);
          byte[] buffer = new byte[1024];
          int n = 0;
          int total = 0;

          while (total < size && (n = dis.read(buffer)) > 0) 
          {
            fos.write(buffer, 0, n);
            total += n;
        }

          txaResponse.appendText("File Saved on Client Side");
        }
      }catch(IOException ex)
      {
        txaResponse.appendText("Error: " + ex.getMessage() + "\n");
        ex.printStackTrace();
      }
    });

    btnUpload.setOnAction(e -> 
    {
      FileChooser fc = new FileChooser();
      File handle = fc.showOpenDialog(this.stage);
      String strFileName = handle.getName();
      int fileId = strListData.length + 1;
      
      sendCommand(out, "UP " + fileId + " " + strFileName + " " + handle.length());
      txaResponse.appendText("Upload Header succesful");

      FileInputStream fis = null;
      try
      {
        fis = new FileInputStream(handle);
        byte[] buffer = new byte[1024];
        int n = 0;

        while((n = fis.read(buffer)) > 0)
        {
          dos.write(buffer, 0, n);
        }
        dos.flush();
        fis.close();
        txaResponse.appendText("Upload succesful");
      }catch(IOException ex)
      {
        ex.printStackTrace();
      }
    });
  }

  private String response(BufferedReader in)
  {
    String response = "";

    try
    {
      response = in.readLine();
    }catch(IOException ex)
    {
      ex.printStackTrace();
    }

    return response;
  }

  private void sendCommand(PrintWriter out, String msg)
  {
    out.println(msg);
    out.flush();
  }
}
