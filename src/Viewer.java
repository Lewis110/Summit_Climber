import java.awt.Color;
import java.awt.Font;
import java.util.ArrayList;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.LayoutManager;
import java.awt.Rectangle;
import java.awt.TexturePaint;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Iterator;
import java.util.concurrent.CopyOnWriteArrayList;

import javax.imageio.ImageIO;
import javax.swing.JPanel;
import javax.swing.Timer;

import util.GameObject;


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
 
 * Credits: Kelly Charles (2020)
 */ 
public class Viewer extends JPanel {
	private long CurrentAnimationTime= 0; 
	private BufferedImage playerSheetHero;
	private BufferedImage playerSheetPenguin;
	private BufferedImage spikeSheet;
	private BufferedImage platformTile;
	private BufferedImage backgroundImage;
	private BufferedImage mountainImage;
	
	private boolean tutorialComplete = false;
	
	
	Model gameworld =new Model(); 
	 
	public Viewer(Model World) {
		this.gameworld=World;
		// TODO Auto-generated constructor stub
		try {
			this.playerSheetPenguin = ImageIO.read(new File("res/characters/TuxClassic.png"));
			this.playerSheetHero = ImageIO.read(new File("res/characters/character-sprites.png"));
			this.spikeSheet = ImageIO.read(new File("res/enemies/ye_Oldy_spike_Guy.png"));
			this.platformTile = ImageIO.read(new File("res/dirt_tile.png"));
			this.backgroundImage = ImageIO.read(new File("res/backgrounds/sky1.png"));
			this.mountainImage = ImageIO.read(new File("res/backgrounds/rocky-mountains.png"));
		}catch(IOException e) {e.printStackTrace();}
		
		
	}

	public Viewer(LayoutManager layout) {
		super(layout);
		// TODO Auto-generated constructor stub
	}

	public Viewer(boolean isDoubleBuffered) {
		super(isDoubleBuffered);
		// TODO Auto-generated constructor stub
	}

	public Viewer(LayoutManager layout, boolean isDoubleBuffered) {
		super(layout, isDoubleBuffered);
		// TODO Auto-generated constructor stub
	}

	public void updateview() {
		
		this.repaint();
		// TODO Auto-generated method stub
		
	}
	
	
	public void paintComponent(Graphics g) {
		
		super.paintComponent(g);
		CurrentAnimationTime++; // runs animation time step 
		
		
		//Draw player Game Object 
		int x1 = (int) gameworld.getPlayer1().getCentre().getX();
		int y1 = (int) gameworld.getPlayer1().getCentre().getY();
		int width1= (int) gameworld.getPlayer1().getWidth();
		int height1 = (int) gameworld.getPlayer1().getHeight();
		String texture1 = gameworld.getPlayer1().getTexture();
		
		int x2 = (int) gameworld.getPlayer2().getCentre().getX();
		int y2 = (int) gameworld.getPlayer2().getCentre().getY();
		int width2 = (int) gameworld.getPlayer2().getWidth();
		int height2 = (int) gameworld.getPlayer2().getHeight();
		String texture2 = gameworld.getPlayer2().getTexture();
		//Draw background 
		drawBackground(g);
		
		//Draw player
		drawPlayer(playerSheetHero, x1, y1, width1, height1, g);
		//drawPlayer(playerSheetPenguin, x2, y2, width2, height2, g);
		  
		//Draw Bullets 
		// change back 
		gameworld.getBullets().forEach((temp) -> 
		{ 
			drawBullet((int) temp.getCentre().getX(), (int) temp.getCentre().getY(), (int) temp.getWidth(), (int) temp.getHeight(), temp.getTexture(),g);	 
		}); 
		
		//Draw Enemies   
		/*
		gameworld.getEnemies().forEach((temp) -> 
		{
			drawEnemies((int) temp.getCentre().getX(), (int) temp.getCentre().getY(), (int) temp.getWidth(), (int) temp.getHeight(), temp.getTexture(),g);	 
		 
	    }); */
		
		drawPlatforms(g);
		
		if(!tutorialComplete) {
			drawTutorial(g);
		}
		
		for(GameObject enemy : gameworld.getEnemies()) {
			drawSprite(enemy, spikeSheet, g, enemy.getLeftTracker());
		}
		
		drawTrackers(g);
	}
	/*
	private void drawEnemies(int x, int y, int width, int height, String texture, Graphics g) {
		File TextureToLoad = new File(texture);  //should work okay on OSX and Linux but check if you have issues depending your eclipse install or if your running this without an IDE 
		try {
			Image myImage = ImageIO.read(TextureToLoad);
			//The spirte is 32x32 pixel wide and 4 of them are placed together so we need to grab a different one each time 
			//remember your training :-) computer science everything starts at 0 so 32 pixels gets us to 31  
			int currentPositionInAnimation= ((int) (CurrentAnimationTime%4 )*32); //slows down animation so every 10 frames we get another frame so every 100ms 
			g.drawImage(myImage, x,y, x+width, y+height, currentPositionInAnimation  , 0, currentPositionInAnimation+31, 32, null); 
			
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} 
		
	}*/

	private void drawBackground(Graphics g)
	{
		
		
		int newWidthSky = backgroundImage.getWidth(getFocusCycleRootAncestor())*3;
		int newHeightSky = mountainImage.getHeight(getFocusCycleRootAncestor())*5;
		g.drawImage(backgroundImage, 0, 0, newWidthSky, newHeightSky, null); 
			
 
		int newWidth = mountainImage.getWidth(getFocusCycleRootAncestor()) * 3;
		int newHeight = mountainImage.getHeight(getFocusCycleRootAncestor())*2;
		g.drawImage(mountainImage, 0, 550, newWidth, newHeight, null); 
			 
	}
	
	private void drawBullet(int x, int y, int width, int height, String texture,Graphics g)
	{
		File TextureToLoad = new File(texture);  //should work okay on OSX and Linux but check if you have issues depending your eclipse install or if your running this without an IDE 
		try {
			Image myImage = ImageIO.read(TextureToLoad); 
			//64 by 128 
			 g.drawImage(myImage, x,y, x+width, y+height, 0 , 0, 63, 127, null); 
			
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	
	private void drawPlatforms(Graphics g) { 
		if (platformTile == null) return;
		ArrayList<Platform> platforms = gameworld.getPlatforms();
		int tileSize = 32;
        
        for (Platform p : platforms) {
        	for(int x = 0; x < p.width; x += tileSize) {
        		for (int y = 0; y< p.height; y+=tileSize) {
        			int drawW = Math.min(tileSize,  p.width-x);
        			int drawH = Math.min(tileSize,  p.height-y);
        			
        			g.drawImage(platformTile, p.x, p.y, (p.x+x+drawW)+100,(p.y+y+drawH) +100, 0, 0, drawW, drawH, null);
        		}
        	}
        	
        	
        }
	}
	

	private void drawPlayer(BufferedImage playerSheet, int x, int y, int width, int height, Graphics g) { 
		//File TextureToLoad = new File(texture);  //should work okay on OSX and Linux but check if you have issues depending your eclipse install or if your running this without an IDE 
			//Image myImage = ImageIO.read(TextureToLoad);
			//The sprite is 32x32 pixel wide and 4 of them are placed together so we need to grab a different one each time 
			//remember your training :-) computer science everything starts at 0 so 32 pixels gets us to 31  
		if (playerSheet == null) return;
//		if(playerSheet == playerSheetHero){
			int spriteW = 32; // Adjust to match the actual pixel width of one sprite
			int spriteH = 32; // Adjust to match the actual pixel height
			int sx1, sy1;
			
			boolean leftMarker = gameworld.isFacingLeft();
			boolean isPunching = gameworld.getController().isKeyPressed('c');
			
			if(isPunching) {
				int kickFrame = (int) ((CurrentAnimationTime % 60)/20);
				sx1 = (1+ kickFrame) * spriteW;
				sy1 = 5 * spriteH;
			}

			    // Logic based on your specific sheet description
			else if (!gameworld.isGrounded()) { 
			        // JUMPING: Cycle through 
				int jumpFrame = (int)((CurrentAnimationTime % 40) / 10);
				if (jumpFrame < 2) { // Row 2, Col 5 & 6
					/*if(gameworld.getCurrentVelocityX() < 0) {
						leftMarker = !leftMarker;
					}*/
					sx1 = (1 + jumpFrame) * spriteW; 
					sy1 = 1 * spriteH ; //this changes which row to take from at index 1
				} else { // Row 3, Col 2 & 3
					sx1 = (1 + (jumpFrame - 2)) * spriteW;
					sy1 = 2 * spriteH; // Row 3 (index 2)
				}
			} else if (Math.abs(gameworld.getCurrentVelocityX()) > 0) {
				// RUNNING: Row 2, Col 1-4
			    int runningRightFrame = (int)((CurrentAnimationTime % 60) / 10);
			    sx1 = (1 + runningRightFrame) * spriteW;
			    sy1 = 2 * spriteH; 
			
			} /*else if (gameworld.getCurrentVelocityX() < 0) {
				
				int runningLeftFrame = (int)((CurrentAnimationTime % 60) / 10);
			    sx1 = (1 + runningLeftFrame) * spriteW;
			    sy1 = 2 * spriteH; 
				leftMarker = !leftMarker;
			}*/
			else {   
				// STANDING: Row 1, Col 1-4
			    int standingFrame = (int)((CurrentAnimationTime % 80) / 20);
			     //System.out.println(standingFrame);
			        
			        //just remember there is some buffer space for title and header (+1 will skip over this)
			    sx1 = (1 + standingFrame) * spriteW; //THIS 1 + GAVE ME SO MUCH TROUBLE!
				sy1 = 1 * spriteH;   //say had difficulty aligning to the character-sprites lineup
			}
			
			if (!leftMarker) {
				g.drawImage(playerSheet, x, y, x + width, y + height, 
		                sx1, sy1, sx1 + spriteW, sy1 + spriteH, null); //right facing
			}
			else {
				g.drawImage(playerSheet, x, y, x + width, y + height, 
		                sx1 + spriteW, sy1, sx1, sy1 + spriteH, null); //left facing
			}
//		}
//		else if (playerSheet == playerSheetPenguin) {
//			int spriteW = 32; // Adjust to match the actual pixel width of one sprite
//			int spriteH = 32; // Adjust to match the actual pixel height
//			int sx1, sy1;
//			
//			boolean leftMarker = gameworld.isFacingLeft();
//			boolean isPunching = gameworld.getController().isKeyPressed('k');
//		}
		
		
	}
	
	private void drawSprite(GameObject obj, Image sheet, Graphics g, boolean facingLeft) {
	    if (sheet == null) return;

	    int spriteW =24; 
	    int spriteH = 24;
	    int xOffset = -2;
	    //int yOffset = 8;
	    
	    //int gap = -15;
	    int sx1, sy1;

	    
	    if (!obj.isWalking() && obj.getOnPlatform()){//FOR NOW
	    	// idle animation
	        int idleFrame = (int)((CurrentAnimationTime % 90) / 30);
	        sx1 = xOffset + ( idleFrame) * (spriteW /*+gap*/);
	        sy1 =  0 * spriteH; // Row 2
	    }
	    else if (obj.getOnPlatform() && obj.getLeftTracker() || obj.getLeftTracker() == false) {
	    	// walking
	        int walkFrame = (int)((CurrentAnimationTime % 60) / 20);
	        sx1 = xOffset + (walkFrame) * (spriteW/*+gap*/);
	        sy1 =   2 * spriteH; // Row 1
	    	
	    }/*else if (playerInProximity()) {
	    	//animations for charging, make "charge function" for attack
	    }*/
	    else {
	    	sx1 = 0;
	    	sy1 = 0;
	    }
	    
	    

	    int x = (int)obj.getCentre().getX();
	    int y = (int)obj.getCentre().getY();
	    int width = obj.getWidth();
	    int height = obj.getHeight();

	    if (!facingLeft) {
	        g.drawImage(sheet, x, y, x + width, y + height, 
	                    sx1, sy1, sx1 + spriteW, sy1 + spriteH, null);
	    } else {
	        g.drawImage(sheet, x, y, x + width, y + height, 
	                    sx1 + spriteW, sy1, sx1, sy1 + spriteH, null);
	    }
	}
	
	
	private void drawTutorial(Graphics g) {
		g.setColor(Color.WHITE);
		g.setFont(new Font("Arial", Font.BOLD, 20));
		float playerX = gameworld.getPlayer1().getCentre().getY();
		float playerY = gameworld.getPlayer1().getCentre().getY();
		
		if (playerY > 850) {
			g.drawString("Welcome, Climber! Use 'A' and 'D to move.", 300, 200); 
		}
		else if (playerY <= 850 && playerY > 650) {
			g.drawString("Good job! Now press 'SPACE' to jump up the mountain.", 280, 200);
		}
		else if (playerY <= 650 && playerY > 450) {
			g.drawString("You have one objective: CLIMB!", 300, 200);
			g.drawString("Watch out for the enemies lurking on the mountain...", 300, 300);
		}
		else {
			g.drawString("Tutorial Complete! Keep climbing Climber!", 320, 200);
			tutorialComplete = true;
		}
		
	}
	
	private void drawTrackers(Graphics g) {
		g.setColor(Color.CYAN);
		g.setFont(new Font("Monospaced", Font.ITALIC, 20));
		
		g.drawString("ALTITUDE: " + (int) (gameworld.getTotalDistanceClimbed()) + "m", 800, 30);
		g.drawString("SCORE: " + gameworld.getScore(), 800, 60);
	}

			/*int currentPositionInAnimation= ((int) ((CurrentAnimationTime%40)/10))*32; //slows down animation so every 10 frames we get another frame so every 100ms 
			g.drawImage(playerSheet, x,y, x+width, y+height, currentPositionInAnimation  , 0, currentPositionInAnimation+31, 32, null); 
			
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} */
		 
		//g.drawImage(img, dx1, dy1, dx2, dy2, sx1, sy1, sx2, sy2, observer));
		//Lighnting Png from https://opengameart.org/content/animated-spaceships  its 32x32 thats why I know to increament by 32 each time 
		// Bullets from https://opengameart.org/forumtopic/tatermands-art 
		// background image from https://www.needpix.com/photo/download/677346/space-stars-nebula-background-galaxy-universe-free-pictures-free-photos-free-images
		
}
		 
	 




/*
 * 
 * 
 *              VIEWER HMD into the world                                                             
                                                                                
                                      .                                         
                                         .                                      
                                             .  ..                              
                               .........~++++.. .  .                            
                 .   . ....,++??+++?+??+++?++?7ZZ7..   .                        
         .   . . .+?+???++++???D7I????Z8Z8N8MD7I?=+O$..                         
      .. ........ZOZZ$7ZZNZZDNODDOMMMMND8$$77I??I?+?+=O .     .                 
      .. ...7$OZZ?788DDNDDDDD8ZZ7$$$7I7III7??I?????+++=+~.                      
       ...8OZII?III7II77777I$I7II???7I??+?I?I?+?+IDNN8??++=...                  
     ....OOIIIII????II?I??II?I????I?????=?+Z88O77ZZO8888OO?++,......            
      ..OZI7III??II??I??I?7ODM8NN8O8OZO8DDDDDDDDD8DDDDDDDDNNNOZ= ......   ..    
     ..OZI?II7I?????+????+IIO8O8DDDDD8DNMMNNNNNDDNNDDDNDDNNNNNNDD$,.........    
      ,ZII77II?III??????DO8DDD8DNNNNNDDMDDDDDNNDDDNNNDNNNNDNNNNDDNDD+.......   .
      7Z??II7??II??I??IOMDDNMNNNNNDDDDDMDDDDNDDNNNNNDNNNNDNNDMNNNNNDDD,......   
 .  ..IZ??IIIII777?I?8NNNNNNNNNDDDDDDDDNDDDDDNNMMMDNDMMNNDNNDMNNNNNNDDDD.....   
      .$???I7IIIIIIINNNNNNNNNNNDDNDDDDDD8DDDDNM888888888DNNNNNNDNNNNNNDDO.....  
       $+??IIII?II?NNNNNMMMMMDN8DNNNDDDDZDDNN?D88I==INNDDDNNDNMNNMNNNNND8:..... 
   ....$+??III??I+NNNNNMMM88D88D88888DDDZDDMND88==+=NNNNMDDNNNNNNMMNNNNND8......
.......8=+????III8NNNNMMMDD8I=~+ONN8D8NDODNMN8DNDNNNNNNNM8DNNNNNNMNNNNDDD8..... 
. ......O=??IIIIIMNNNMMMDDD?+=?ONNNN888NMDDM88MNNNNNNNNNMDDNNNMNNNMMNDNND8......
........,+++???IINNNNNMMDDMDNMNDNMNNM8ONMDDM88NNNNNN+==ND8NNNDMNMNNNNNDDD8......
......,,,:++??I?ONNNNNMDDDMNNNNNNNNMM88NMDDNN88MNDN==~MD8DNNNNNMNMNNNDND8O......
....,,,,:::+??IIONNNNNNNDDMNNNNNO+?MN88DN8DDD888DNMMM888DNDNNNNMMMNNDDDD8,.... .
...,,,,::::~+?+?NNNNNNNMD8DNNN++++MNO8D88NNMODD8O88888DDDDDDNNMMMNNNDDD8........
..,,,,:::~~~=+??MNNNNNNNND88MNMMMD888NNNNNNNMODDDDDDDDND8DDDNNNNNNDDD8,.........
..,,,,:::~~~=++?NMNNNNNNND8888888O8DNNNNNNMMMNDDDDDDNMMNDDDOO+~~::,,,.......... 
..,,,:::~~~~==+?NNNDDNDNDDNDDDDDDDDNNND88OOZZ$8DDMNDZNZDZ7I?++~::,,,............
..,,,::::~~~~==7DDNNDDD8DDDDDDDD8DD888OOOZZ$$$7777OOZZZ$7I?++=~~:,,,.........   
..,,,,::::~~~~=+8NNNNNDDDMMMNNNNNDOOOOZZZ$$$77777777777II?++==~::,,,......  . ..
...,,,,::::~~~~=I8DNNN8DDNZOM$ZDOOZZZZ$$$7777IIIIIIIII???++==~~::,,........  .  
....,,,,:::::~~~~+=++?I$$ZZOZZZZZ$$$$$777IIII?????????+++==~~:::,,,...... ..    
.....,,,,:::::~~~~~==+?II777$$$$77777IIII????+++++++=====~~~:::,,,........      
......,,,,,:::::~~~~==++??IIIIIIIII?????++++=======~~~~~~:::,,,,,,.......       
.......,,,,,,,::::~~~~==+++???????+++++=====~~~~~~::::::::,,,,,..........       
.........,,,,,,,,::::~~~======+======~~~~~~:::::::::,,,,,,,,............        
  .........,.,,,,,,,,::::~~~~~~~~~~:::::::::,,,,,,,,,,,...............          
   ..........,..,,,,,,,,,,::::::::::,,,,,,,,,.,....................             
     .................,,,,,,,,,,,,,,,,.......................                   
       .................................................                        
           ....................................                                 
               ....................   .                                         
                                                                                
                                                                                
                                                                 GlassGiant.com
                                                                 */
