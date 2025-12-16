import javax.swing.JFrame;

public class App {
  public static void main(String[] args) throws Exception {


    int rc = 21;
    int cc = 19;
    int tileSize = 32;
    int boardWidth = cc * tileSize;
    int boardHieght = rc * tileSize;
    JFrame frame = new JFrame("Pac Man");

   // frame.setVisible(true);
    frame.setSize(boardWidth, boardHieght);
    frame.setLocationRelativeTo(null);
    frame.setResizable(false);
    frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    PacMan pacManGame=new PacMan();
    frame.add(pacManGame);
    frame.pack();
    //pacManGame.requestFocus();
    frame.setVisible(true);
    pacManGame.requestFocusInWindow();
    
  }
}
