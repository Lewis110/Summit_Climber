import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.HashMap;


//Lewis Stenson, 24236096
/*
 * Created by Abraham Campbell on 15/01/2020.
 *   Copyright (c) 2020  Abraham Campbell

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
   
   (MIT LICENSE ) e.g do what you want with this :-) 
 */ 

//Singeton pattern
public class Controller implements KeyListener {
       
	   private static boolean KeyAPressed= false;
	   private static boolean KeyDPressed= false;
	   private static boolean keyCPressed= false;
	   private static boolean KeySpacePressed= false;
	   private static boolean KeyMPressed= false;
	   private static boolean KeySlashPressed= false;
	   private static boolean KeyLPressed= false;
	   private static boolean KeyBracketPressed = false;
	   private static HashMap<Character, Boolean> keysPressed = new HashMap<>();
	   
	   private static final Controller instance = new Controller();
	   
	 public Controller() { 
	}
	 
	 public static Controller getInstance(){
	        return instance;
	    }
	   
	@Override
	// Key pressed , will keep triggering 
	public void keyTyped(KeyEvent e) { 
		 
	}

	@Override
	public void keyPressed(KeyEvent e) 
	{ 
		switch (e.getKeyChar()) 
		{
			case 'a':setKeyAPressed(true);break;  
			case 'd':setKeyDPressed(true);break;
			case ' ':setKeySpacePressed(true);break;   
			case 'm':setKeyMPressed(true);break;  
			case '/':setKeySlashPressed(true);break;
			case 'l':setKeyLPressed(true);break;
			case ']':setKeyBracketPressed(true);break;
		    default:
		    	//System.out.println("Controller test:  Unknown key pressed");
		        break;
		}
		keysPressed.put(e.getKeyChar(), true);
		
	 // You can implement to keep moving while pressing the key here . 
		
	}

	@Override
	public void keyReleased(KeyEvent e) 
	{ 
		switch (e.getKeyChar()) 
		{
			case 'a':setKeyAPressed(false);break;  
			case 'd':setKeyDPressed(false);break;
			case ' ':setKeySpacePressed(false);break;   
			case 'm':setKeyMPressed(false);break;  
			case '/':setKeySlashPressed(false);break;
			case 'l':setKeyLPressed(false);break;
			case ']':setKeyBracketPressed(false);break;
			
		    default:
		    	//System.out.println("Controller test:  Unknown key pressed");
		        break;
		}
		keysPressed.put(e.getKeyChar(), false);
		
	
	}


	public boolean isKeyPressed(char key) {
		return keysPressed.getOrDefault(key, false);
	}

	public void setKeyPressed(char key, boolean pressed) {
		keysPressed.put(key, pressed);
	}
	
	public boolean isKeyAPressed() {
		return KeyAPressed;
	}


	public void setKeyAPressed(boolean keyAPressed) {
		KeyAPressed = keyAPressed;
	}


	public boolean isKeyDPressed() {
		return KeyDPressed;
	}


	public void setKeyDPressed(boolean keyDPressed) {
		KeyDPressed = keyDPressed;
	}

	public boolean isKeySpacePressed() {
		return KeySpacePressed;
	}


	public void setKeySpacePressed(boolean keySpacePressed) {
		KeySpacePressed = keySpacePressed;
	} 
	
	
	public boolean isKeyMPressed() {
		return KeyMPressed;
	}


	public void setKeyMPressed(boolean keyMPressed) {
		KeyMPressed = keyMPressed;
	} 
	
	public boolean isKeyLPressed() {
		return KeyLPressed;
	}


	public void setKeyLPressed(boolean keyLPressed) {
		KeyLPressed = keyLPressed;
	} 
	
	public boolean isKeyBracketPressed() {
		return KeyBracketPressed;
	}


	public void setKeyBracketPressed(boolean keyBracketPressed) {
		KeyBracketPressed = keyBracketPressed;
	} 
	
	public boolean isKeSlashPressed() {
		return KeySlashPressed;
	}


	public void setKeySlashPressed(boolean keySlashPressed) {
		KeySlashPressed = keySlashPressed;
	}

	public static boolean isKeyCPressed() {
		return keyCPressed;
	}

	public static void setKeyCPressed(boolean keyCPressed) {
		Controller.keyCPressed = keyCPressed;
	} 
	
	 
}

/*
 * 
 * KEYBOARD :-) . can you add a mouse or a gamepad 

 *@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@ @@@@@@@@@@@@@@@

  @@@     @@@@    @@@@    @@@@    @@@@     @@@     @@@     @@@     @@@     @@@  

  @@@     @@@     @@@     @@@@     @@@     @@@     @@@     @@@     @@@     @@@  

  @@@     @@@     @@@     @@@@    @@@@     @@@     @@@     @@@     @@@     @@@  

@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@

@     @@@     @@@     @@@      @@      @@@     @@@     @@@     @@@     @@@     @

@     @@@   W   @@@     @@@      @@      @@@     @@@     @@@     @@@     @@@     @

@@    @@@@     @@@@    @@@@    @@@@    @@@@     @@@     @@@     @@@     @@@     @

@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@N@@@@@@@@@@@@@@@@@@@@@@@@@@@

@@@     @@@      @@      @@      @@      @@@     @@@     @@@     @@@     @@@    

@@@   A   @@@  S     @@  D     @@      @@@     @@@     @@@     @@@     @@@     @@@    

@@@@ @  @@@@@@@@@@@@ @@@@@@@    @@@@@@@@@@@@    @@@@@@@@@@@@     @@@@   @@@@@   

    @@@     @@@@    @@@@    @@@@    $@@@     @@@     @@@     @@@     @@@     @@@

    @@@ $   @@@      @@      @@ /Q   @@ ]M   @@@     @@@     @@@     @@@     @@@

    @@@     @@@      @@      @@      @@      @@@     @@@     @@@     @@@     @@@

@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@

@       @@@                                                @@@       @@@       @

@       @@@              SPACE KEY       @@@        @@ PQ     

@       @@@                                                @@@        @@        

@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@
 * 
 * 
 * 
 * 
 * 
 */
