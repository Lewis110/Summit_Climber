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
import util.Platform;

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
	private BufferedImage necroSheet;
	private BufferedImage bubbleImage;
	private BufferedImage fireballImage;

	private boolean tutorialFinished = false;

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
			this.necroSheet = ImageIO.read(new File("res/enemies/YeOldyNecroGuy.png"));
			this.bubbleImage = ImageIO.read(new File("res/powerup/Power_template.png"));
			this.fireballImage = ImageIO.read(new File("res/attacks/fireball.png"));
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


		//Draw background
		drawBackground(g);

		//Draw players
		drawPlayer(playerSheetHero, gameworld.getPlayer1(), g);
		if (gameworld.isTwoPlayerMode()) {
			drawPlayer(playerSheetPenguin, gameworld.getPlayer2(), g);
			if (gameworld.isPlayer2InBubble()) {
				int bx = (int) gameworld.getPlayer2().getCentre().getX() - 10;
				int by = (int) gameworld.getPlayer2().getCentre().getY() - 10;
				int bw = gameworld.getPlayer2().getWidth() + 20;
				int bh = gameworld.getPlayer2().getHeight() + 20;
				g.drawImage(bubbleImage, bx, by, bw, bh, null);
			}
		}

		//Draw Fireballs
		for (GameObject fb : gameworld.getBullets()) {
			int fx = (int) fb.getCentre().getX();
			int fy = (int) fb.getCentre().getY();
			g.drawImage(fireballImage, fx, fy, fb.getWidth() * 3, fb.getHeight()*3, null);
		}

		//Draw Enemies
		/*
		gameworld.getEnemies().forEach((temp) ->
		{
			drawEnemies((int) temp.getCentre().getX(), (int) temp.getCentre().getY(), (int) temp.getWidth(), (int) temp.getHeight(), temp.getTexture(),g);

	    }); */

		drawPlatforms(g);

		if(!gameworld.isModeSelected()) {
			drawModeSelection(g);
			drawTutorial(g, tutorialFinished);
		}

		if(gameworld.getDif() == null && gameworld.isModeSelected()) {
			drawDifSelection(g);
		}


		for(GameObject enemy : gameworld.getEnemies()) {
			if (enemy == gameworld.getBoss()) {
				drawSprite(enemy, necroSheet, g, enemy.getLeftTracker());
			} else {
				drawSprite(enemy, spikeSheet, g, enemy.getLeftTracker());
			}
		}

		drawTrackers(g);

		if (gameworld.isDialogueActive()) {
			drawDialogue(g);
		}

		if (gameworld.isBossFightActive() && gameworld.getBoss() != null) {
			drawBossHealthBar(g);
		}

		if (gameworld.isVictory()) {
			drawVictoryScreen(g);
		}

		if (gameworld.isGameLost()) {
			drawDefeatScreen(g);
		}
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

//		if(gameworld.getEndGame()) {
//			int px1 = 32;
//			int py1 = 30;
//			 for (int x = 0; x<px1; x+=tileSize) {
//				 for(int y = 0; y< py1; y+=tileSize) {
//					 int drawW = Math.min(tileSize,  px1 - x);
//					 int drawH = Math.min(drawW, py1-y);
//
//					 g.drawImage(platformTile, px1, py1, (px1 + x+ drawW)+100, (py1 + y + drawH), 0, 0, drawW, drawH, null);
//				 }
//			 }
//
//		}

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


	private void drawPlayer(BufferedImage playerSheet, GameObject player, Graphics g) {
		if (playerSheet == null || player == null) return;

		int x = (int) player.getCentre().getX();
		int y = (int) player.getCentre().getY();
		int width = player.getWidth();
		int height = player.getHeight();
		int spriteW = player.getSpriteW();
		int spriteH = player.getSpriteH();
		int sx1, sy1;

		boolean leftMarker = player.isFacingLeft();
		boolean isPunching = Controller.getInstance().isKeyPressed(player.getAttackKey());

		if(isPunching) {
			int kickFrame = (int) ((CurrentAnimationTime % 60)/20);
			sx1 = (1+ kickFrame) * spriteW;
			sy1 = 5 * spriteH;
		}
		else if (!player.getOnPlatform()) {
			// JUMPING
			int jumpFrame = (int)((CurrentAnimationTime % 40) / 10);
			if (jumpFrame < 2) {
				sx1 = (1 + jumpFrame) * spriteW;
				sy1 = 1 * spriteH;
			} else {
				sx1 = (1 + (jumpFrame - 2)) * spriteW;
				sy1 = 2 * spriteH;
			}
		} else if (Math.abs(player.getCurrentVelocityX()) > 0) {
			// RUNNING
			int runningRightFrame = (int)((CurrentAnimationTime % 60) / 10);
			sx1 = (1 + runningRightFrame) * spriteW;
			sy1 = 2 * spriteH;
		}
		else {
			// STANDING
			int standingFrame = (int)((CurrentAnimationTime % 80) / 20);
			sx1 = (1 + standingFrame) * spriteW;
			sy1 = 1 * spriteH;
		}

		if (!leftMarker) {
			g.drawImage(playerSheet, x, y, x + width, y + height,
					sx1, sy1, sx1 + spriteW, sy1 + spriteH, null);
		}
		else {
			g.drawImage(playerSheet, x, y, x + width, y + height,
					sx1 + spriteW, sy1, sx1, sy1 + spriteH, null);
		}
	}

	private void drawSprite(GameObject obj, Image sheet, Graphics g, boolean facingLeft) {
	    if (sheet == null) return;

	    int spriteW =32;
	    int spriteH = 32;

	    int sx1, sy1;

	    // Boss uses idle animation during dialogue or rest phase
	    if ((gameworld.isDialogueActive() || gameworld.isBossResting()) && obj == gameworld.getBoss()) {
	        int idleFrame = (int)((CurrentAnimationTime % 120) / 30);
	        sx1 = (1 + idleFrame) * spriteW;
	        sy1 = 1 * spriteH;
	    } else if (gameworld.getPlayer1().getPlatform() == obj.getPlatform()) {
	    	if(Math.abs(gameworld.getPlayer1().getCentre().getX() - obj.getCentre().getX()) > 30) {
	    		int walkFrame = (int)((CurrentAnimationTime % 90) / 15);
		        sx1 = (1+walkFrame) * (spriteW/*+gap*/);
		        sy1 =  2 * spriteH;
	    	}
	    	else {
	    		int chargeFrame = (int) ((CurrentAnimationTime % 30)/10);
		    	sx1 = (1+chargeFrame) * spriteW;
		    	sy1 = 5* spriteH;
	    	}

	    }
	    else if (!obj.isWalking() && obj.getOnPlatform()){//FOR NOW
	    	// idle animation
	        int idleFrame = (int)((CurrentAnimationTime % 120) / 30);
	        sx1 =(1+ idleFrame) * (spriteW /*+gap*/);
	        sy1 =  1 * spriteH; // Row 2
	    }
	    else if (obj.getOnPlatform() && obj.getLeftTracker() || obj.getLeftTracker() == false) {
	    	// walking
	        int walkFrame = (int)((CurrentAnimationTime % 90) / 15);
	        sx1 = (1+walkFrame) * (spriteW/*+gap*/);
	        sy1 =  2 * spriteH; // Row 1
	    }else {
	    	int idleFrame = (int)((CurrentAnimationTime % 120) / 30);
	        sx1 =(1+ idleFrame) * (spriteW /*+gap*/);
	        sy1 =  1 * spriteH;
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

	private void drawDifSelection(Graphics g) {
		int platformTop = 925;

		int pillarHeight = 170;
		int pillarWidth = 50;

		// Left pillar - "Easy"
		int leftPillarX = 600;
		int leftPillarY = platformTop - pillarHeight;

		g.setColor(new Color(70, 130, 180, 128));
		g.fillRect(leftPillarX, leftPillarY, pillarWidth, pillarHeight);
		g.setColor(new Color(60, 50, 40));
		g.drawRect(leftPillarX, leftPillarY, pillarWidth, pillarHeight);
		g.setColor(Color.WHITE);
		g.setFont(new Font("Arial", Font.BOLD, 20));
		g.drawString("Easy", leftPillarX, leftPillarY + 65);

		//middle Pillar - "Medium
		int middlePillarX = 700;
		int middlePillarY = platformTop - pillarHeight;
		g.setColor(new Color(0, 0, 255, 128));
		g.fillRect(middlePillarX, middlePillarY, pillarWidth, pillarHeight);
		g.setColor(new Color(60, 50, 40));
		g.drawRect(middlePillarX, middlePillarY, pillarWidth, pillarHeight);
		g.setColor(Color.YELLOW);
		g.setFont(new Font("Arial", Font.BOLD, 20));
		g.drawString("Medium", middlePillarX, middlePillarY + 30);
		// Right Pillar - "EXTREME"
		int rightPillarX = 800;
		int rightPillarY = platformTop - pillarHeight;
		g.setColor(new Color(0, 0, 255, 128));
		g.fillRect(rightPillarX, rightPillarY, pillarWidth, pillarHeight);
		g.setColor(new Color(60, 50, 40));
		g.drawRect(rightPillarX, rightPillarY, pillarWidth, pillarHeight);
		g.setColor(Color.RED);
		g.setFont(new Font("Arial", Font.BOLD, 20));
		g.drawString("Extreme", rightPillarX, rightPillarY);

	}

	private void drawModeSelection(Graphics g) {
		// Find ground platform top (first platform y)
		int platformTop = 925;

		int pillarHeight = 170;
		int pillarWidth = 160;

		// Left pillar - "SOLO RUN"
		int leftPillarX = 50;
		int leftPillarY = platformTop - pillarHeight;

		g.setColor(new Color(70, 130, 180, 128));
		g.fillRect(leftPillarX, leftPillarY, pillarWidth, pillarHeight);
		g.setColor(new Color(60, 50, 40)); //sets the boundary
		g.drawRect(leftPillarX, leftPillarY, pillarWidth, pillarHeight);
		g.setColor(Color.WHITE);
		g.setFont(new Font("Arial", Font.BOLD, 20));
		g.drawString("SOLO RUN", leftPillarX + 25, leftPillarY + 65);

		// Right pillar - "2 PLAYER"
		int rightPillarX = 300;
		int rightPillarY = platformTop - pillarHeight;
		g.setColor(new Color(0, 0, 255, 128));
		g.fillRect(rightPillarX, rightPillarY, pillarWidth, pillarHeight);
		g.setColor(new Color(60, 50, 40)); //sets the boundary
		g.drawRect(rightPillarX, rightPillarY, pillarWidth, pillarHeight);
		g.setColor(Color.WHITE);
		g.setFont(new Font("Arial", Font.BOLD, 20));
		g.drawString("2 PLAYER", rightPillarX + 25, rightPillarY + 65);
	}

	private void drawTutorial(Graphics g, boolean tutorialFinished) {
		g.setColor(Color.WHITE);
		g.setFont(new Font("Arial", Font.BOLD, 18));
		float playerX = gameworld.getPlayer1().getCentre().getX();

		if (playerX >= 800) {
			//spawn area
			g.drawString("Welcome, Climber! Use A and D to move left and right.", 250, 300);
			g.drawString("Walk to a pillar to choose your mode!", 310, 330);

		}else if (playerX >= 650 && playerX <= 800) {
			g.drawString("Press SPACE to jump. Press again mid-air for a double jump!", 220, 300);
			g.drawString("Player 2: B/M to move, H to jump, J to attack", 280, 330);
		}
		else if (playerX >= 500 && playerX < 650) {
			// Near Solo pillar
			g.drawString("Press C to slash enemies that block your path!", 270, 300);
			g.drawString("But beware -- they'll knock you back!", 310, 330);
		}
		else {
			// Edgesa
			g.drawString("GOAL: Climb as high as you can!", 340, 300);
			g.drawString("Score = Altitude + Enemy Kills. The summit awaits!", 270, 330);
			gameworld.setTutorialFinished(true);
		}

	}

	private void drawTrackers(Graphics g) {
		g.setColor(Color.CYAN);
		g.setFont(new Font("Monospaced", Font.ITALIC, 20));

		g.drawString("ALTITUDE: " + (int) (gameworld.getTotalDistanceClimbed()) + "m", 800, 30);
		g.drawString("SCORE: " + gameworld.getScore(), 800, 60);
	}

	private void drawDialogue(Graphics g) {
		int boxX = 50;
		int boxY = 700;
		int boxW = 900;
		int boxH = 120;

		// Semi-transparent black background
		g.setColor(new Color(0, 0, 0, 180));
		g.fillRect(boxX, boxY, boxW, boxH);
		g.setColor(new Color(128, 0, 128));
		g.drawRect(boxX, boxY, boxW, boxH);

		// Speaker name
		g.setColor(new Color(180, 0, 255));
		g.setFont(new Font("Arial", Font.BOLD, 20));
		g.drawString("Necromancer", boxX + 15, boxY + 25);

		// Dialogue text
		int idx = gameworld.getDialogueIndex();
		String[] lines = gameworld.getBossDialogue();
		if (idx < lines.length) {
			g.setColor(Color.WHITE);
			g.setFont(new Font("Arial", Font.PLAIN, 18));
			g.drawString(lines[idx], boxX + 15, boxY + 60);
		}

		// Prompt
		g.setColor(Color.GRAY);
		g.setFont(new Font("Arial", Font.ITALIC, 14));
		g.drawString("Press SPACE to continue...", boxX + 15, boxY + 100);
	}

	private void drawBossHealthBar(Graphics g) {
		int barX = 300;
		int barY = 20;
		int barW = 400;
		int barH = 25;
		int maxHP;
		switch (gameworld.getDif()) {
			case "Medium": maxHP = 15; break;
			case "EXTREME": maxHP = 25; break;
			default: maxHP = 10; break;
		}
		int currentHP = gameworld.getBoss().getHealth();

		// Background
		g.setColor(new Color(40, 40, 40, 200));
		g.fillRect(barX - 2, barY - 2, barW + 4, barH + 4);

		// Red remaining HP
		float ratio = Math.max(0, (float) currentHP / maxHP);
		int fillW = Math.min((int) (barW * ratio), barW);
		g.setColor(new Color(180, 0, 0));
		g.fillRect(barX, barY, fillW, barH);

		// Border
		g.setColor(new Color(128, 0, 128));
		g.drawRect(barX - 2, barY - 2, barW + 4, barH + 4);

		// Label
		g.setColor(Color.WHITE);
		g.setFont(new Font("Arial", Font.BOLD, 16));
		g.drawString("NECROMANCER", barX + barW / 2 - 55, barY + 18);
	}

	private void drawVictoryScreen(Graphics g) {
		int cx = getWidth() / 2;
		int cy = getHeight() / 2;

		// Darken overlay
		g.setColor(new Color(0, 0, 0, 150));
		g.fillRect(0, 0, getWidth(), getHeight());

		// Victory message
		g.setColor(new Color(255, 215, 0));
		g.setFont(new Font("Arial", Font.BOLD, 26));
		String msg = gameworld.getVictoryMessage();
		g.drawString(msg, cx - g.getFontMetrics().stringWidth(msg) / 2, cy - 40);

		// Final score
		g.setColor(Color.WHITE);
		g.setFont(new Font("Arial", Font.BOLD, 20));
		String score = "Final Score: " + gameworld.getScore();
		g.drawString(score, cx - g.getFontMetrics().stringWidth(score) / 2, cy);

		// Restart prompt
		g.setColor(Color.LIGHT_GRAY);
		g.setFont(new Font("Arial", Font.ITALIC, 18));
		String restart = "Press SPACE to play again";
		g.drawString(restart, cx - g.getFontMetrics().stringWidth(restart) / 2, cy + 50);
	}

	private void drawDefeatScreen(Graphics g) {
		int cx = getWidth() / 2;
		int cy = getHeight() / 2;

		// Darken overlay
		g.setColor(new Color(0, 0, 0, 150));
		g.fillRect(0, 0, getWidth(), getHeight());

		// Defeat message
		g.setColor(new Color(200, 0, 0));
		g.setFont(new Font("Arial", Font.BOLD, 26));
		String msg = "You Lose!";
		g.drawString(msg, cx - g.getFontMetrics().stringWidth(msg) / 2, cy - 40);

		// Final score
		g.setColor(Color.WHITE);
		g.setFont(new Font("Arial", Font.BOLD, 20));
		String score = "Final Score: " + gameworld.getScore();
		g.drawString(score, cx - g.getFontMetrics().stringWidth(score) / 2, cy);

		// Restart prompt
		g.setColor(Color.LIGHT_GRAY);
		g.setFont(new Font("Arial", Font.ITALIC, 18));
		String restart = "Press SPACE to play again";
		g.drawString(restart, cx - g.getFontMetrics().stringWidth(restart) / 2, cy + 50);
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
