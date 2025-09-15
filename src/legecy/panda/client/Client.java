package legecy.panda.client;

import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.Scene;

public class Client extends Application
{
  public static void main(String[] args)
  {
    Application.launch(args);
  }

  @Override
  public void start(Stage stage) throws Exception
  {
    ClientHandler client = new ClientHandler(stage);

    Scene scene = new Scene(client, 700, 500);

    stage.setTitle("Client");
    stage.setScene(scene);
    stage.show();
  }  
}
