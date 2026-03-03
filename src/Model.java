import java.util.ArrayList;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;

import util.GameObject;
import util.Point3f;
import util.Vector3f; 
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
 */ 
public class Model {
	
	 private  GameObject Player1;
	 private GameObject Player2;
	 private Controller controller = Controller.getInstance();
	 private  CopyOnWriteArrayList<GameObject> EnemiesList  = new CopyOnWriteArrayList<GameObject>();
	 private  CopyOnWriteArrayList<GameObject> BulletList  = new CopyOnWriteArrayList<GameObject>();
	 private ArrayList<Platform> platforms = new ArrayList<>();
	 private boolean tutorialFinished = false;
	 
	 private int Score=0;

	 private float gravity = -0.5f;
	 private float jumpStrength = 14.0f;
	 private int floorLevel = 900;
	 private int totalDistanceClimbed = 0;
	 private int enemiesKilled;
	 private int scorePenalty = 0;
	 private boolean twoPlayerMode = false;
	 private boolean modeSelected = false;
	 private boolean player2InBubble = false;
	 private String dif = null;
	 private boolean endGame = false;

	 private GameObject boss;
	 private boolean bossSpawned = false;
	 private boolean bossFightActive = false;
	 private boolean victory = false;
	 private boolean gameLost = false;
	 private boolean dialogueActive = false;
	 private int dialogueIndex = 0;
	 private boolean dialogueKeyReleased = true;
	 private int fireballCooldown = 0;
	 private int fireballsFired = 0;
	 private int bossRestTimer = 0;

	 private String[] bossDialogue = {
		 "So... you've made it to the summit.",
		 "I am the Necromancer of the Old World.",
		 "Many have climbed... none have survived what comes next.",
		 "Prepare yourself, climber!"
	 };

	public Model() {
		 //setup game world
		//Player 1
		Player1= new GameObject("res/characters/character-sprites.png",50,50,new Point3f(950,850,0));
		Player1.setLeftKey('a'); 
		Player1.setRightKey('d'); 
		Player1.setJumpKey(' '); 
		Player1.setAttackKey('c');
		Player1.setSpriteW(32); 
		Player1.setSpriteH(32);

		//Player 2
		Player2 = new GameObject("res/characters/TuxClassic.png", 50,50, new Point3f(700, -500, 0));
		Player2.setLeftKey('b'); 
		Player2.setRightKey('m'); 
		Player2.setJumpKey('h'); 
		Player2.setAttackKey('j');
		Player2.setSpriteW(32); 
		Player2.setSpriteH(32);
		//Enemies  starting with four 
		platforms.add(new Platform(0, 925, 1000, 30, null));
		/*
		platforms.add(new Platform(400, 700, 10, 32));
	    platforms.add(new Platform(200, 850, 10, 32));
		platforms.add(new Platform(600, 550, 10, 32));
		platforms.add(new Platform(700, 500, 10, 32));*/
		//EnemiesList.add(new GameObject("res/enemies/yeOldyNecroGuy.png", 50, 50, new Point3f(400, 850, 0)));
		//EnemiesList.add(new GameObject("res/enemies/yeOldyNecroGuy.png", 50, 50, new Point3f(200, 850, 0)));
		/*EnemiesList.add(new GameObject("res/UFO.png",50,50,new Point3f(((float)Math.random()*50+400 ),0,0))); 
		
		*/
		
	    
	}
	
	private void checkModeSelection() {
		float px = Player1.getCentre().getX();

		// "Solo Run" pillar: x 150-300
		if (getTutorialFinished() && px >= 50 && px <= 220 && controller.isKeyPressed('c')) {
			twoPlayerMode = false;
			modeSelected = true;
		}
		// "2 Player" pillar: x 600-750
		else if (getTutorialFinished() && px >= 300 && px <= 470 && controller.isKeyPressed('c')) {
			twoPlayerMode = true;
			modeSelected = true;
			// Place Player2 next to Player1
			Player2.getCentre().setX(Player1.getCentre().getX() + 60);
			Player2.getCentre().setY(Player1.getCentre().getY());
		}
	}
	
	private void checkDifSelection() {
		float px = Player1.getCentre().getX();
		
		if(px >= 550 && px <= 600 && controller.isKeyPressed('c')) {
			dif = "easy";
		}
		else if (px >= 650 && px <= 700 && controller.isKeyPressed('c')) {
			dif = "medium";
		}
		else if (px >= 750 && px <= 800 && controller.isKeyPressed('c')) {
			dif = "EXTREME";
		}
		
		// TODO Auto-generated method stub
		
	}
	
	// This is the heart of the game , where the model takes in all the inputs ,decides the outcomes and then changes the model accordingly. 
	public void gamelogic()
	{
		if (!modeSelected) {
			playerLogic(Player1);
			checkModeSelection();
			return;
		}
		if(dif == null && modeSelected) {
			playerLogic(Player1);
			if(twoPlayerMode) {
				if (player2InBubble) {
					bubbleLogic(Player2);
				} else {
					playerLogic(Player2);
					playerCollision(Player1, Player2);
				}
				checkPlayer2Bubble();
			}
			checkDifSelection();
			return;
		}
		// Victory — check for restart
		if (victory) {
			if (controller.isKeyPressed(' ')) {
				resetGame();
			}
			return;
		}
		// Defeat — check for restart
		if (gameLost) {
			if (controller.isKeyPressed(' ')) {
				resetGame();
			}
			return;
		}

		if (endGame) {
			// Detect player landing on the endgame platform (width==1000)
			if (!dialogueActive && !bossFightActive && bossSpawned) {
				for (Platform p : platforms) {
					if (p.width == 1000 && Player1.getPlatform() == p) {
						dialogueActive = true;
						dialogueIndex = 0;
						break;
					}
				}
			}
			// When dialogue is active, handle SPACE to advance and freeze all movement
			if (dialogueActive) {
				if (controller.isKeyPressed(' ') && dialogueKeyReleased) {
					dialogueIndex++;
					dialogueKeyReleased = false;
					if (dialogueIndex >= bossDialogue.length) {
						dialogueActive = false;
						bossFightActive = true;
					}
				}
				if (!controller.isKeyPressed(' ')) {
					dialogueKeyReleased = true;
				}
				return; // freeze all movement during dialogue
			}
		}
		// Full game logic after mode selected
		spawnPlatforms();
		playerLogic(Player1);
		if (twoPlayerMode) {
			if (player2InBubble) {
				bubbleLogic(Player2);
			} else {
				playerLogic(Player2);
				playerCollision(Player1, Player2);
			}
			checkPlayer2Bubble();
		}
		// Camera follows Player1
		applyCameraScroll(Player1, Player2);
		Score = (int) (totalDistanceClimbed / 4) + (enemiesKilled * 250) - scorePenalty;
		if (Score < 0) {
			gameLost = true;
			return;
		}
		// Enemy Logic
		enemyLogic();
		// Boss AI
		if (bossFightActive) {
			bossLogic();
			fireballLogic();
		}
		// interactions between objects
		gameLogic();
	}


	

	private void gameLogic() { 
		
		
		// this is a way to increment across the array list data structure 

		
		//see if they hit anything 
		// using enhanced for-loop style as it makes it alot easier both code wise and reading wise too 
//		for (GameObject temp : EnemiesList)      
//		{
//		for (GameObject Bullet : BulletList) 
//		{
//			if ( Math.abs(temp.getCentre().getX()- Bullet.getCentre().getX())< temp.getWidth() 
//				&& Math.abs(temp.getCentre().getY()- Bullet.getCentre().getY()) < temp.getHeight())
//			{
//				EnemiesList.remove(temp);
//				BulletList.remove(Bullet);
//				Score++;
//				enemiesKilled++;
//			}  
//		}
//		}
		
		
	}

	private void enemyLogic() {
		// TODO Auto-generated method stub
		for (GameObject enemy : EnemiesList)
		{
			if (enemy == boss) continue; // boss handled by bossLogic()
		    boolean onGround = false;
 		    float enemyX = enemy.getCentre().getX();
		    float enemyY = enemy.getCentre().getY();
			float enemyWidth = enemy.getWidth();
			float enemyHeight = enemy.getHeight();
			
			for (Platform platform : platforms) {
				int platRight = platform.x + platform.width + 100;
				if(enemyX + enemyWidth > platform.x && enemyX < platRight) {
					if (enemyY + enemyHeight >= platform.y - 5
							&& enemyY + enemyHeight<= platform.y + 10) {
						enemy.getCentre().setY(platform.y - enemyHeight);
						onGround = true;
						enemy.setPlatform(platform);

						if (!enemy.getLeftTracker() && (enemyX + enemyWidth) >= platRight) {
	                        enemy.setLeftTracker(true); // Turn Left
	                    }
	                    // If moving LEFT and reaching the LEFT edge of platform
	                    else if (enemy.getLeftTracker() && enemyX <= platform.x) {
	                        enemy.setLeftTracker(false); // Turn Right
	                    }
						break;
					}
				}
				
				
			}
			
			
			enemy.setOnPlatform(onGround);
			
			boolean chasing = false;
			if (Player1.getPlatform() != null && Player1.getPlatform() == enemy.getPlatform()) { //If player1 is on platform
				float walkSpeed = (Player1.getCentre().getX() >= enemy.getCentre().getX()) ? 1 : -1;
				enemy.getCentre().ApplyVector(new Vector3f(walkSpeed, 0, 0));
				enemy.setLeftTracker(walkSpeed < 0);
				chasing = true;
				if(Math.abs(Player1.getCentre().getX() - enemy.getCentre().getX()) < 30) {
					enemyAttack(enemy, Player1);
				}
			}
			if (twoPlayerMode && !chasing && Player2.getPlatform() != null && Player2.getPlatform() == enemy.getPlatform()) { //if player2 is on platform
				float walkSpeed = (Player2.getCentre().getX() >= enemy.getCentre().getX()) ? 1 : -1;
				enemy.getCentre().ApplyVector(new Vector3f(walkSpeed, 0, 0));
				enemy.setLeftTracker(walkSpeed < 0);
				chasing = true;
				if(Math.abs(Player2.getCentre().getX() - enemy.getCentre().getX()) < 30) {
					enemyAttack(enemy, Player2);
				}
			}
			if (!chasing && onGround && enemy.isWalking()) {
				float walkSpeed = enemy.getLeftTracker() ? -0.5f : 0.5f;
				enemy.getCentre().ApplyVector(new Vector3f(walkSpeed, 0, 0));
				enemy.setVelocityY(0);
			} else if (!chasing && onGround && !enemy.isWalking()) {
				// idle — stay still
			}
//			else {
//				//enemy falling
//				enemy.getCentre().ApplyVector(new Vector3f(0, -2.0f, 0));
//				enemy.setVelocityY(-2.0f);
//			}
			 
			//see if they get to the top of the screen ( remember 0 is the top )
			
		}
		
		//EnemiesList.removeIf(e -> e.getCentre().getY() > 1500);
		
		/*if (EnemiesList.size()<2)
		{
			while (EnemiesList.size()<6)
			{
				EnemiesList.add(new GameObject("res/YeOldyNecroGuy.png",50,50,new Point3f(((float)Math.random()*1000),-50,0))); 
			}
		}*/
	}

	private void bulletLogic() {
		// TODO Auto-generated method stub
		// move bullets 
	  
//		for (GameObject temp : BulletList) 
//		{
//		    //check to move them
//			  
//			temp.getCentre().ApplyVector(new Vector3f(0,1,0));
//			//see if they hit anything 
//			
//			//see if they get to the top of the screen ( remember 0 is the top 
//			if (temp.getCentre().getY()==0)
//			{
//			 	BulletList.remove(temp);
//			} 
//		} 
		
	}

	private void playerLogic(GameObject Player) {
		boolean foundLanding = false;

		// resets horizontal velocity each frame
		Player.setCurrentVelocityX(0);

		// Apply and decay knockback
		if (Player.getKnockbackX() != 0) {
			Player.getCentre().ApplyVector(new Vector3f(Player.getKnockbackX(), 0, 0));
			Player.setKnockbackX(Player.getKnockbackX() * 0.85f); // decay
			if (Math.abs(Player.getKnockbackX()) < 0.3f) {
				Player.setKnockbackX(0);
			}
		}
		if (Player.getHitCooldown() > 0) {
			Player.setHitCooldown(Player.getHitCooldown() - 1);
		}
		if (Player.getPunchCooldown() > 0) {
			Player.setPunchCooldown(Player.getPunchCooldown() - 1);
		}

		if(Controller.getInstance().isKeyPressed(Player.getLeftKey())) {
			Player.setCurrentVelocityX(-3);
			Player.setFacingLeft(true);
		}

		if(Controller.getInstance().isKeyPressed(Player.getRightKey())){
			Player.setCurrentVelocityX(3);
			Player.setFacingLeft(false);
		}

		Player.getCentre().ApplyVector(new Vector3f(Player.getCurrentVelocityX(),0,0));

		if(Controller.getInstance().isKeyPressed(Player.getJumpKey()))
		{
			if (Player.getJumpsRemaining() == 2) {
				Player.setVelocityY(jumpStrength);
				Player.setOnPlatform(false);
				Player.setPlatform(null);
				Player.setJumpsRemaining(Player.getJumpsRemaining() - 1);
				Controller.getInstance().setKeyPressed(Player.getJumpKey(), false);
			}else if(Player.getJumpsRemaining() == 1) {
				Player.setVelocityY(jumpStrength - 2);
				Player.setJumpsRemaining(Player.getJumpsRemaining() - 1);
			}
		}

		Player.getCentre().ApplyVector(new Vector3f(0, (int)Player.getVelocityY(), 0));

		// FLOOR COLLISION
		if(Player.getVelocityY() <= 0)
		{
			for (Platform p: platforms) {
				if (Player.getCentre().getX() + 10 > p.x - 15 && Player.getCentre().getX() - Player.getWidth() - 10 < p.x + p.width + 15) {
					if (Player.getCentre().getY() >= p.y - Player.getHeight() && Player.getCentre().getY() <= p.y + Player.getHeight()) {
						Player.getCentre().setY(p.y - Player.getHeight());
						Player.setVelocityY(0);
						foundLanding = true;
						Player.setPlatform(p);
						break;
					}
				}
			}
		}

		Player.setOnPlatform(foundLanding);

		if (!Player.getOnPlatform()) {
			Player.setVelocityY(Player.getVelocityY() + gravity);
			Player.setPlatform(null);
			
		} else {
			Player.setVelocityY(0);
			Player.setJumpsRemaining(2);
		}

		// Attack (with punch cooldown during boss fight)
		if(controller.isKeyPressed(Player.getAttackKey())) {
			if (!bossFightActive || Player.getPunchCooldown() == 0) {
				performSlash(Player);
				if (bossFightActive) {
					Player.setPunchCooldown(50);
				}
			}
		}
	}

	private void checkPlayer2Bubble() {
		if (!player2InBubble && Player2.getCentre().getY() > 1000) {
			player2InBubble = true;
			Player2.getCentre().setY(900);
			Player2.setVelocityY(0);
			Player2.setOnPlatform(false);
			Player2.setPlatform(null);
		}
	}

	private void bubbleLogic(GameObject player) {
		// Drift X toward Player1's position
		float diffx = Player1.getCentre().getX() - player.getCentre().getX();
		if (Math.abs(diffx) > 1f) {
			player.getCentre().ApplyVector(new Vector3f(Math.signum(diffx) * 2f, 0, 0));
		}

		// Rise upward (negative Y = higher on screen)
		player.getCentre().ApplyVector(new Vector3f(0, 6f, 0));

		// Pop when 100 pixels above Player1
		if (player.getCentre().getY() <= Player1.getCentre().getY() - 100) {
			player2InBubble = false;
			player.setVelocityY(0);
			player.setJumpsRemaining(2);
		}
	}

	private void applyCameraScroll(GameObject scrollPlayer, GameObject otherPlayer) {
		float scrollAmount = 400 - scrollPlayer.getCentre().getY();

		// Pin scroll player to center
		scrollPlayer.getCentre().setY(400);

		// Shift the other player by the same amount
		otherPlayer.getCentre().setY(otherPlayer.getCentre().getY() + scrollAmount);

		// Shift all platforms
		for (Platform p : platforms) {
			p.y += scrollAmount;
		}

		// Shift all enemies
		for (GameObject enemy : EnemiesList) {
			enemy.getCentre().ApplyVector(new Vector3f(0, -scrollAmount, 0));
		}

		// Shift all fireballs
		for (GameObject fb : BulletList) {
			fb.getCentre().ApplyVector(new Vector3f(0, -scrollAmount, 0));
		}

		totalDistanceClimbed += scrollAmount;
		if (totalDistanceClimbed < 0) totalDistanceClimbed = 0;
	}

	private void performSlash(GameObject Player) {
		float slashRange = 80;
		float playerX = Player.getCentre().getX();
		float playerY = Player.getCentre().getY();

		for (GameObject enemy : EnemiesList) {
			float enemyX = enemy.getCentre().getX();
			float enemyY = enemy.getCentre().getY();

			if(Math.abs(playerY - enemyY) < 50) {
				boolean inRange = false;
				if (Player.isFacingLeft()) {
					inRange = (enemyX < playerX && enemyX > playerX - slashRange);
				} else {
					inRange = (enemyX > playerX && enemyX < playerX + slashRange);
				}
				if (inRange) {
					if (enemy == boss) {
						boss.setHealth(boss.getHealth() - 1);
						if (boss.getHealth() <= 0) {
							EnemiesList.remove(boss);
							boss = null;
							bossFightActive = false;
							victory = true;
						}
						break;
					} else {
						EnemiesList.remove(enemy);
						enemiesKilled++;
					}
				}
			}
		}
	}
	
	private void enemyAttack(GameObject enemy, GameObject player) {
		float attackRange = 30;
		
		
		float enemyX = enemy.getCentre().getX();
		float enemyY = enemy.getCentre().getY();
		float playerX = player.getCentre().getX();
		float playerY = player.getCentre().getY();
		if (player.getVelocityY() == 0) { //means players can be 
			if (player.getHitCooldown() == 0 && Math.abs(enemyY - playerY) < 30) {
				if (Math.abs(enemyX - playerX) < attackRange) {
					// Knockback: push player away from enemy
					float knockDirection;
					if(playerX >= enemyX) {
						knockDirection = 20f;
					}
					else{
						knockDirection = -20f;
					}
					player.setKnockbackX(knockDirection);
					player.setVelocityY(5f);  // small upward pop
					player.setHitCooldown(90); // ~1.5 sec invulnrability at 60fps
					scorePenalty += 100;
				}
			}
		}
		
		
			
		
		
	}
	
	private void bossLogic() {
		if (boss == null) return;
		// Decrement boss hit cooldown
		if (boss.getHitCooldown() > 0) {
			boss.setHitCooldown(boss.getHitCooldown() - 1);
		}
		// Platform collision for boss
		for (Platform platform : platforms) {
			int platRight = platform.x + platform.width + 100;
			if (boss.getCentre().getX() + boss.getWidth() > platform.x && boss.getCentre().getX() < platRight) {
				if (boss.getCentre().getY() + boss.getHeight() >= platform.y - 5
						&& boss.getCentre().getY() + boss.getHeight() <= platform.y + 10) {
					boss.getCentre().setY(platform.y - boss.getHeight());
					boss.setOnPlatform(true);
					boss.setPlatform(platform);
					break;
				}
			}
		}
		// Rest phase: boss stands idle after firing 3 fireballs
		if (bossRestTimer > 0) {
			bossRestTimer--;
			return;
		}
		// Chase Player1 at speed 2
		float dx = Player1.getCentre().getX() - boss.getCentre().getX();
		float chaseSpeed = (dx > 0) ? 2 : -2;
		boss.getCentre().ApplyVector(new Vector3f(chaseSpeed, 0, 0));
		boss.setLeftTracker(chaseSpeed < 0);
		// Attack Player1 if within range
		if (Math.abs(Player1.getCentre().getX() - boss.getCentre().getX()) < 40
				&& Math.abs(Player1.getCentre().getY() - boss.getCentre().getY()) < 50) {
			bossAttack(boss, Player1);
		}
		// Attack Player2 if 2-player and on same platform
		if (twoPlayerMode && !player2InBubble && Player2.getPlatform() != null
				&& boss.getPlatform() != null && Player2.getPlatform() == boss.getPlatform()) {
			if (Math.abs(Player2.getCentre().getX() - boss.getCentre().getX()) < 40
					&& Math.abs(Player2.getCentre().getY() - boss.getCentre().getY()) < 50) {
				bossAttack(boss, Player2);
			}
		}
		// Fireball attack
		fireballCooldown++;
		if (fireballCooldown >= 120) {
			fireballCooldown = 0;
			fireballsFired++;
			float bossX = boss.getCentre().getX() + boss.getWidth() / 2;
			float bossY = boss.getCentre().getY() + boss.getHeight() / 2;
			// Pick target: nearest player
			float targetX = Player1.getCentre().getX() + Player1.getWidth() / 2;
			float targetY = Player1.getCentre().getY() + Player1.getHeight() / 2;
			if (twoPlayerMode && !player2InBubble) {
				float d1 = Math.abs(bossX - targetX) + Math.abs(bossY - targetY);
				float p2x = Player2.getCentre().getX() + Player2.getWidth() / 2;
				float p2y = Player2.getCentre().getY() + Player2.getHeight() / 2;
				float d2 = Math.abs(bossX - p2x) + Math.abs(bossY - p2y);
				if (d2 < d1) { targetX = p2x; targetY = p2y; }
			}
			float dirX = targetX - bossX;
			float dirY = targetY - bossY;
			float length = (float) Math.sqrt(dirX * dirX + dirY * dirY);
			if (length > 0) { dirX /= length; dirY /= length; }
			float speed = 5f;
			GameObject fireball = new GameObject("res/attacks/fireball.png", 30, 30,
					new Point3f(bossX - 15, bossY - 15, 0));
			fireball.setKnockbackX(dirX * speed);
			fireball.setVelocityY(dirY * speed);
			BulletList.add(fireball);
			if (fireballsFired >= 3) {
				bossRestTimer = 240;
				fireballsFired = 0;
			}
		}
	}

	private void fireballLogic() {
		for (GameObject fb : BulletList) {
			// move fireball along its direction, bypassing boundary clamping
			fb.getCentre().setX(fb.getCentre().getX() + fb.getKnockbackX());
			fb.getCentre().setY(fb.getCentre().getY() + fb.getVelocityY());

			float fbX = fb.getCentre().getX();
			float fbY = fb.getCentre().getY();
			int fbW = fb.getWidth();
			int fbH = fb.getHeight();

			// fireball hits Player1
			if (Player1.getHitCooldown() == 0
					&& fbX + fbW > Player1.getCentre().getX() && fbX < Player1.getCentre().getX() + Player1.getWidth()
					&& fbY + fbH > Player1.getCentre().getY() && fbY < Player1.getCentre().getY() + Player1.getHeight()) {
				float knockDir = (Player1.getCentre().getX() >= fbX) ? 20f : -20f;
				Player1.setKnockbackX(knockDir);
				Player1.setVelocityY(5f);  // small upward pop
				Player1.setHitCooldown(90); // ~1.5 sec invulnerability at 60fps
				scorePenalty += 100;
				BulletList.remove(fb);
				continue;
			}

			// fireball hits Player2
			if (twoPlayerMode && !player2InBubble && Player2.getHitCooldown() == 0
					&& fbX + fbW > Player2.getCentre().getX() && fbX < Player2.getCentre().getX() + Player2.getWidth()
					&& fbY + fbH > Player2.getCentre().getY() && fbY < Player2.getCentre().getY() + Player2.getHeight()) {
				float knockDir = (Player2.getCentre().getX() >= fbX) ? 20f : -20f;
				Player2.setKnockbackX(knockDir);
				Player2.setVelocityY(5f);  // small upward pop
				Player2.setHitCooldown(90); // ~1.5 sec invulnerability at 60fps
				scorePenalty += 100;
				BulletList.remove(fb);
				continue;
			}

			// remove fireballs that fly off screen
			if (fbX < -100 || fbX >  900 || fbY < 0 || fbY > 900) {
				BulletList.remove(fb);
			}
		}
	}

	private void bossAttack(GameObject bossObj, GameObject player) {
		if (player.getHitCooldown() > 0) return;
		if (bossObj.getHitCooldown() > 0) return;
		float playerX = player.getCentre().getX();
		float bossX = bossObj.getCentre().getX();
		float knockDirection = (playerX >= bossX) ? 25f : -25f;
		player.setKnockbackX(knockDirection);
		player.setVelocityY(7f);
		player.setHitCooldown(90);
		bossObj.setHitCooldown(60);
		scorePenalty += 200;
	}

	private void playerCollision(GameObject p1, GameObject p2) {
		float p1x = p1.getCentre().getX();
		float p1y = p1.getCentre().getY();
		float p2x = p2.getCentre().getX();
		float p2y = p2.getCentre().getY();
		int w1 = p1.getWidth(), h1 = p1.getHeight();
		int w2 = p2.getWidth(), h2 = p2.getHeight();

		// Check horizontal overlap
		boolean overlapX = (p1x + w1 > p2x) && (p1x < p2x + w2);
		if (!overlapX) return;

		float p1Bottom = p1y + h1;
		float p2Bottom = p2y + h2;

		// Head-bounce: P1 landing on P2
		if (p1.getVelocityY() <= 0 && p1Bottom >= p2y && p1Bottom <= p2y + 15 && p1y < p2y) {
			p1.getCentre().setY(p2y - h1);
			p1.setVelocityY(0);
			p1.setOnPlatform(true);
			p1.setJumpsRemaining(2);
			return;
		}
		// Head-bounce: P2 landing on P1
		if (p2.getVelocityY() <= 0 && p2Bottom >= p1y && p2Bottom <= p1y + 15 && p2y < p1y) {
			p2.getCentre().setY(p1y - h2);
			p2.setVelocityY(0);
			p2.setOnPlatform(true);
			p2.setJumpsRemaining(2);
			return;
		}

		// Side push: full AABB overlap
		boolean overlapY = (p1y + h1 > p2y) && (p1y < p2y + h2);
		if (overlapX && overlapY) {
			float overlapLeft = (p1x + w1) - p2x;
			float overlapRight = (p2x + w2) - p1x;
			float pushAmount = Math.min(overlapLeft, overlapRight);
			float half = pushAmount / 2.0f;

			if (p1x < p2x) {
				p1.getCentre().setX(p1x - half);
				p2.getCentre().setX(p2x + half);
			} else {
				p1.getCentre().setX(p1x + half);
				p2.getCentre().setX(p2x - half);
			}
		}
	}

	private void spawnPlatforms() {
		if(getTotalDistanceClimbed() >= 10000 && endGame == false) {
			// Find the current highest platform and place endgame platform above it
			Platform highest = platforms.get(0);
			for (Platform p : platforms) {
				if (p.y < highest.y) highest = p;
			}
			platforms.add(new Platform(0, highest.y - 200, 1000, 30, null));
			boss = new GameObject("res/enemies/YeOldyNecroGuy.png", 80, 80,
				new Point3f(500, highest.y - 280, 0));
			boss.setSpriteW(32);
			boss.setSpriteH(32);
			switch(getDif()) {
			case "Easy":
				boss.setHealth(10);
				break;
				
			case "Medium":
				boss.setHealth(15);
				break;
				
			case "EXTREME":
				boss.setHealth(25);
				break;
			}
			boss.setWalking(false);
			bossSpawned = true;
			EnemiesList.add(boss);
			setEndGame(true);
		}
		else if (endGame == true) {
			
		}
		else {
			Platform highest = platforms.get(0);
			for (Platform p : platforms) {  //finds platform highest up on the screen 
				if (p.y < highest.y) {
					highest = p;
				}
			}
			
			if (highest.y > -100) {
				Random rand = new Random();
				
				
				int platformsPerBatch = 1 + rand.nextInt(3);
				
				for(int i = 0; i < platformsPerBatch; i++) {
					int verticalVariation = 100 - 	rand.nextInt(200);
					int newY = highest.y - (160 + verticalVariation);
					int newX = rand.nextInt(700);
					
					int newWidth = 20 + rand.nextInt(60);
					
					GameObject enemy = null;
					if(dif.equals("easy")) {
						if (rand.nextInt(10) < 3) {
							enemy = new GameObject("res/enemies/Ye_Oldy_Spike_Guy.png", 50, 50, new Point3f(newX+(newWidth/2), newY - 50, 0));
							enemy.setWalking(rand.nextBoolean());
							EnemiesList.add(enemy);
						}
					}
					else if(dif.equals("medium")) {
						if (rand.nextInt(10) < 5) {
							enemy = new GameObject("res/enemies/Ye_Oldy_Spike_Guy.png", 50, 50, new Point3f(newX+(newWidth/2), newY - 50, 0));
							enemy.setWalking(rand.nextBoolean());
							EnemiesList.add(enemy);
						
						}
					}
					else if(dif.equals("EXTREME")) {
						enemy = new GameObject("res/enemies/Ye_Oldy_Spike_Guy.png", 50, 50, new Point3f(newX+(newWidth/2), newY - 50, 0));
						enemy.setWalking(rand.nextBoolean());
						EnemiesList.add(enemy);
					}
	
					platforms.add(new Platform(newX, newY, newWidth, 32, enemy));
					
					
				}
				
				
				System.out.println("spawned a batch of " + platformsPerBatch);
				
				//platforms.removeIf(q -> q.y > 1500);
				
			}
		}
		
	}

//	private void CreateBullet() {
//		BulletList.add(new GameObject("res/Bullet.png",32,64,new Point3f(Player.getCentre().getX(),Player.getCentre().getY(),0.0f)));
//
//	}

	private void resetGame() {
		// Reset players to spawn positions
		Player1.getCentre().setX(950);
		Player1.getCentre().setY(850);
		Player1.setVelocityY(0);
		Player1.setKnockbackX(0);
		Player1.setHitCooldown(0);
		Player1.setPunchCooldown(0);
		Player1.setOnPlatform(false);
		Player1.setPlatform(null);
		Player1.setJumpsRemaining(2);
		Player1.setFacingLeft(false);

		Player2.getCentre().setX(700);
		Player2.getCentre().setY(-500);
		Player2.setVelocityY(0);
		Player2.setKnockbackX(0);
		Player2.setHitCooldown(0);
		Player2.setPunchCooldown(0);
		Player2.setOnPlatform(false);
		Player2.setPlatform(null);
		Player2.setJumpsRemaining(2);
		Player2.setFacingLeft(false);

		// Clear world
		EnemiesList.clear();
		BulletList.clear();
		platforms.clear();
		platforms.add(new Platform(0, 925, 1000, 30, null));

		// Reset score and tracking
		Score = 0;
		totalDistanceClimbed = 0;
		enemiesKilled = 0;
		scorePenalty = 0;

		// Reset game state
		tutorialFinished = false;
		twoPlayerMode = false;
		modeSelected = false;
		player2InBubble = false;
		dif = null;
		endGame = false;

		// Reset boss state
		boss = null;
		bossSpawned = false;
		bossFightActive = false;
		victory = false;
		gameLost = false;
		dialogueActive = false;
		dialogueIndex = 0;
		dialogueKeyReleased = true;
		fireballCooldown = 0;
		fireballsFired = 0;
		bossRestTimer = 0;

		// Consume the space key so it doesn't immediately trigger a jump
		controller.setKeyPressed(' ', false);
	}

	public GameObject getPlayer1() {
		return Player1;
	}
	
	public GameObject getPlayer2() {
		return Player2;
	}

	public CopyOnWriteArrayList<GameObject> getEnemies() {
		return EnemiesList;
	}
	
	public CopyOnWriteArrayList<GameObject> getBullets() {
		return BulletList;
	}

	public int getScore() {
		return Score;
	}

	public ArrayList<Platform> getPlatforms(){
		return platforms;
	}

	public int getTotalDistanceClimbed() {
		// TODO Auto-generated method stub
		return totalDistanceClimbed;
	}
	
	public Controller getController() {
		return controller;
	}

	public boolean isPlayer2InBubble() { return player2InBubble; }

	public boolean isTwoPlayerMode() {
		return twoPlayerMode;
	}

	public boolean isModeSelected() {
		return modeSelected;
	}
	
	public boolean getTutorialFinished() {
		return tutorialFinished;
	}
	
	public void setTutorialFinished(boolean tutorialFinished) {
		this.tutorialFinished = tutorialFinished;
	}

	public String getDif() {
		return dif;
	}

	public void setDif(String dif) {
		this.dif = dif;
	}

	public boolean getEndGame() {
		return endGame;
	}
	
	public void setEndGame(boolean endGame) {
		this.endGame = endGame;
	}

	public GameObject getBoss() { return boss; }
	public boolean isBossFightActive() { return bossFightActive; }
	public boolean isDialogueActive() { return dialogueActive; }
	public int getDialogueIndex() { return dialogueIndex; }
	public String[] getBossDialogue() { return bossDialogue; }
	public boolean isVictory() { return victory; }
	public boolean isGameLost() { return gameLost; }
	public String getVictoryMessage() { return "The Necromancer has been defeated! The summit is yours!"; }
	public boolean isBossResting() { return bossRestTimer > 0; }

	public String getCurrentMusicPhase() {
		if (endGame) return "bossfight";
		if (dif != null) return "climbing";
		return "tutorial";
	}
}





/* MODEL OF your GAME world 
 * MMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWWWWNNNXXXKKK000000000000KKKXXXNNNWWWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWWNXXK0OOkkxddddooooooolllllllloooooooddddxkkOO0KXXNWWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWWNXK0OkxddooolllllllllllllllllllllllllllllllllllllllloooddxkO0KXNWWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWNXK0OkdooollllllllooddddxxxkkkOOOOOOOOOOOOOOOkkxxdddooolllllllllllooddxO0KXNWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWNK0kxdoollllllloddxkO0KKXNNNNWWWWWWMMMMMMMMMMMMMWWWWNNNXXK00Okkxdoollllllllloodxk0KNWWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWXKOxdooolllllodxkO0KXNWWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWWWNXK0OkxdolllllolloodxOKXWWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWNKOxdoolllllodxO0KNWWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWNXKOkdolllllllloodxOKNWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWX0kdolllllooxk0KNWWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWNK0kdolllllllllodk0XWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWX0xdolllllodk0XNWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWWWWMMMMMMMMMMMWN0kdolllllllllodx0XWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWX0xoollllodxOKNWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWWWWMMMMMMMMMMWNXKOkkkk0WMMMMMMMMMMMMWNKkdolllloololodx0XWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWN0kdolllllox0XWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWNXK0kxk0KNWWWWNX0OkdoolllooONMMMMMMMMMMMMMMMWXOxolllllllollodk0XWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWXOdollllllllokXMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWN0xooollloodkOOkdoollllllllloxXWMMMMMMMMMMMMMMMWXkolllllllllllllodOXWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWN0koolllllllllllokNMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWKxolllllllllllllllllllllllllllox0XWWMMMMMMMMMWNKOdoloooollllllllllllok0NWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWX0xoolllllllllllllloONMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWKxllolllllllllllllllllloollllllolodxO0KXNNNXK0kdoooxO0K0Odolllollllllllox0XWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMMMMMMMMMMMMWXOdolllllllllllllllllokXMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMNkolllllllllloolllllllllllllllllllolllloddddoolloxOKNWMMMWNKOxdolollllllllodOXWMMMMMMMMMMMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMMMMMMMMMMWXOdolllolllllllllllllloxKWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMXxlllolllllloxkxolllllllllllllllllolllllllllllllxKWMWWWNNXXXKKOxoollllllllllodOXWMMMMMMMMMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMMMMMMMMWXOdollllllllllllllllllllokNMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMNOollllllllllxKNKOxooollolllllllllllllllllllolod0XX0OkxdddoooodoollollllllllllodOXWMMMMMMMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMMMMMMMN0xollllllllllllllllllllllld0NMMMMMMMMMMMMMMMMMMMMMMMWWNKKNMMMMMMMMMMMW0dlllllllllokXWMWNKkoloolllllllllllllllllllolokkxoolllllllllllllollllllllllllllox0NMMMMMMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMMMMMWKxolllllllllllllllllllllllllloONMMMMMMMMMMMMMMMMMMMWNKOxdookNMMMMMMMMMWXkollllllodx0NWMMWWXkolooollllllllllllllllllllooollllllllllllllolllllllllllloooolloxKWMMMMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMMMWXOdllllllllllllllooollllllllollld0WMMMMMMMMMMMMMMMMWXOxollllloOWMMMMMMMWNkollloodxk0KKXXK0OkdoollllllllllllllllllllllllllllllollllllllloollllllollllllllllllldOXWMMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMMN0xolllllllllllolllllllllllloodddddONMMMMMMMMMMMMMMMNOdolllllllokNMMMMMMWNkolllloddddddoooolllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllox0NMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMWXkolllllllllllllllllllodxxkkO0KXNNXXXWMMMMMMMMMMMMMMNkolllllllllod0NMMMMMNOollllloollllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllolllllllllllllokXWMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMWKxollllllllllllllllllox0NWWWWWMMMMMMMMMMMMMMMMMMMMMMW0dlllllllllllookKNWWNOolollloolllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllloxKWMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMN0dlllllllllllllllllllldKWMMMMMMMMMMMMMMMMMMMMMMMMMMMMNkoloolllollllolloxO0Odllllllllllllllllllllllllllllllllllllllllllllollllllllllllllllllllllllllllllllllllllllllllllld0NWMMMMMMMMMMMMM
MMMMMMMMMMMMMXkolllllllllllllllllolllxXMMMMMMMMMMMMMMMMMMMMMMMMMMMMMXOO0KKOdollllllllllooolllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllloONWMMMMMMMMMMMM
MMMMMMMMMMMWXkollllllllllllllllllllllxXMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWMMMMWNKOxoollllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllokXWMMMMMMMMMMM
MMMMMMMMMMWKxollllllllllllllllllllllokNMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWWKxollllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllloxKWMMMMMMMMMM
MMMMMMMMMWKxollllllllllllodxkkkkkkkO0XWMMMMMMMMMMMMMMMMMMMMMMMMMMMMNKOkO0KK0OkdolllllloolllllllllllloooollllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllloxKWMMMMMMMMM
MMMMMMMMWKxllllllllllolodOXWWWWWWWWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMXxolloooollllllllllllllllloollllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllxKWMMMMMMMM
MMMMMMMWKxlllllllllollokXWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMXxololllllllooolloollllloolloooolllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllxKWMMMMMMM
MMMMMMWXxllllllllooodkKNWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMKdloollllllllllololodxxddddk0KK0kxxxdollolllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllxXWMMMMMM
MMMMMMXkolllllodk0KXNWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMKdllollllllllllllodOXWWNXXNWMMMMWWWNX0xolollllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllokNMMMMMM
MMMMMNOollllodONWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMW0dooollllllllllllodOXNWWWWWWMMMMMMMMMWXOddxxddolllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllloONMMMMM
MMMMW0dllllodKWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWNKKK0kdlllllllllllloodxxxxkkOOKNWMMMMMMWNNNNNXKOkdooooollllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllld0WMMMM
MMMWKxllllloOWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMNkolllllollllllllllllllllodOKXWMMMMMMMMMMMMWNXKK0OOkkkxdooolllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllxKWMMM
MMMNkollllokXMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWWXOdlllllolllllllllllloloolllooxKWMMMMMMMMMMMMMMMMMMMMWWWNXKOxoollllllllllllllllllllllllllllllllllllllllllllllllllllllllllolokNMMM
MMW0ollllldKWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWNKOOkxdollllllllllllllllllllllllllllox0NWMMMMWWNNXXKKXNWMMMMMMMMMWNKOxolllolllllllllllllllllllllllllllllllllllllllllllllllllllllllo0WMM
MMXxllllloONMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWXkolllllllllllllllllllllllllllllllllllooxO000OkxdddoooodkKWMMMMMMMMMMWXxllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllxXWM
MWOollllldKWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMXkollllllllllllllllllllllllllllllllllllllllllllllllllllllld0WMMMMMMMMMWKdlllllllllllllllllllllllllllllllllllllllllllllllllllllllllllloOWM
MXxllllloONMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWXkollllllllllllllllllllllllllllllllllooollllllllllllllllllold0WMMMMMMWN0dolllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllxXM
W0ollllld0WMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMNKkdolllllllllllllllllllllllllllllllllllllllllllllllllolllllllllokKXNWWNKkollllllllloxdollllllllolllllllllllllllllllllllllolllllllllllllolo0W
NkllllloxXMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMNkollllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllodxkkdoolollllllllxKOolllllllllllllllllllllllollooollllllloolllllloolllllkN
KxllllloONMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMW0doolllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllkX0dlllllllllllllllllllloollloOKKOkxdddoollllllllllllllxK
Oolllllo0WMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMXxllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllxXXkollllooolllllllllllllllloONMMMWNNNXX0xolllllllllolloO
kolllllo0WMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMNOollllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllxXWXkollollllllllllllllllllodKMMMMMMMMMMWKxollllolollolok
kllllllo0WMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMW0dlllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllloolllllllllxXWWXkolllllllllllllllolllloONMMMMMMMMMMMW0dllllllllllllk
xollolld0WMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMXxllllolllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllloollllllolloONMMN0xoolllllllolllllllloxXWMMMMMMMMMMMMXxollllllloollx
dollllld0WMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMXxlllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllloollld0WMMWWXOdollollollllllloxXWMMMMMMMMMMMMMNOollllllokkold
olllllld0WMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMNxlllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllldONMMMMWXxollllolllllox0NWMMMMMMMMMMMMMMNOollllllxXOolo
llllllld0WMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWXxllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllloONMMMMMXxddxxxxkkO0XWMMMMMMMMMMMMMMMMMNOolllllxKW0olo
llllllld0WMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWKdlllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllldONWMMMWNXNNWWWMMMMMMMMMMMMMMMMMMMMMMMW0dllollOWW0oll
llllllld0WMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMNOolllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllloxO0KXXXXKKKXNWMMMMMMMMMMMMMMMMMMMMMMMNOdolllkNWOolo
ollllllo0WMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMW0dllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllooooddooloodkKWMMMMMMMMMMMMMMMMMMMMMMWXOolldKNOooo
dollllloONMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWKxolllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllloollllo0WMMMMMMMMMMMMMMMMMMMMMMMMXkold0Nkold
xollllloxXMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMXxllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllollokNMMMMMMMMMMMMMMMMMMMMMMMMMWOookXXxolx
xolllllloONWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWKxolllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllokXWMMMMMMMMMMMMMMMMMMMMMMMMMN00XW0dlox
kollllllloxOKXXNNWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWXOxollllllllllllllllllllllllllllllolllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllolllllolo0WMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWOollk
OolllllllllloodddkKWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWNKOkkxddooooollllllllllooodxxdollolllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllokXWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMNkoloO
KdllllllllllllllllxXMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWWWNXXXK0OOkkkkkkkkOKXXXNNX0xolllllllllllllllllllllllllllllllllllllllllllllllllllllllloollllllllloox0NMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMKdlldK
NkllllollloolllllldKWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWWWWWWMMMMMMMMMWNOdlllllllllllllllllllllllllllllllllllllllllllllllllllllllollllllllodOKNWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWOolokN
WOolllllllllllolllokXWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWKxollllllllllllllllllllllllllllllllllllllllllllllllllllllllllllod0NWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWXxolo0W
WXxllllllllllllllllox0NWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWKxollllllllllllllllllllllllllllllllllllllllllllllllllllllllllokXWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMNOollxXM
MWOollllllllllllllooloxKWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWKdllllllllllllllllllllllllllllllllllllllllllllllllllllloolld0NMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWKdlloOWM
MWXxllolllllllllllllllldOXWWNNK00KXWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMW0dllllllllllllllllllllllllllllllllllllllllllllllllllllllod0WMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWKxollxXWM
MMWOollllllllloollllllolodxkxdollodk0XWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMNOollllllllllllllllllllllllllllllllllllllllllllllllllodxOXWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWWN0dlllo0WMM
MMMXxllolllllllllllllllllllllllllllloox0NMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMN0dooollllllllllllllllllllllllllllllllllllllllllllodOXNWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWKOkxxolllokNMMM
MMMW0dlllllllllllllllllllolllllllollollokXMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWXOdoolllllllllllllllllllllllllllllllllllllllllllxKWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWNOoollllllldKWMMM
MMMMNOollllllllllllllllllllllllllllllllloOWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWXKOdolllllllllllllllllllllllllllllllllllllllloONMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMNOolllllllloOWMMMM
MMMMMXkollllllllllllllllllllllllllllllllokNMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMW0dlllllllllllllllllllllllllllllllllllllllld0WMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMW0dllolllllokNMMMMM
MMMMMWXxlllllllllllllllllllllllllllllllloxXMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMW0ollllllllllllllllllllllllllllllllllllllldKWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWOollllllllxXWMMMMM
MMMMMMWKdlllllllllllllllllllllllllllllllokNMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMXxolllllllllllllllllllllllllllllllllllllloONWWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMNOolllllllxKWMMMMMM
MMMMMMMW0dlllllllllllllllllllllllllllllloOWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMW0dlllloollllllllllllllllllllllllllllllllloxkOKKXXKKXNMMMMMMMMMMMMMMMMMMMMMMMMNOolllllldKWMMMMMMM
MMMMMMMMW0dllllllllllllllllllllllllllllldKMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWKdlllllllllllllllllllllllllllllllllllllllllllloooood0WMMMMMMMMMMMMMMMMMMMMMMMNOollolldKWMMMMMMMM
MMMMMMMMMW0dlllllllllllllllllllllllllllokXMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMW0dllllllllllllllllllllllllllllllolllllllllllllllllld0WMMMMMMMMMMMMMMMMMMMMMMWKxllllldKWMMMMMMMMM
MMMMMMMMMMW0dlllllllllllllllllllllllllloxXMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMNkolllllllllllllllllllllllllllllllllllllllllllllllllxXMMMMMMMMMMMMMMMMMMMMMWXOdolllldKWMMMMMMMMMM
MMMMMMMMMMMWKxollllllllllllllllllllllllloOWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMW0dlllllllllllllllllllllllllllllllloolllllllolllollllkNMMMMMMMMMMMMMMMMMMMWXOdolllloxKWMMMMMMMMMMM
MMMMMMMMMMMMWKxollllllllllllllllllllllllod0WMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMNkoloollllllllllllllllllllllllllllloddollllllllllllld0WMMMMMMMMMMMMMMMWWNKOdolllllokXWMMMMMMMMMMMM
MMMMMMMMMMMMMWXkollllllllllllllllllllllllldKMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMW0dllollllllllllllllllllllllllllllld0XOollllllllllllkNMMMMMMMMMMMMWNK0OkxollllllloONWMMMMMMMMMMMMM
MMMMMMMMMMMMMMMNOdlllllllllllllllllllllllokXMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMN0dlllllllllllllllllllllllllolllld0NWN0dlllllloodxkKWMMMMMMMMMMMMNOollllllllllld0NMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMWKxolollllllllllllllllllokXWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMNOolllllllllllllllllllllllllllldONMMMWKkdoooxOXNNWMMMMMMMMMMMMMNOollllllllllokXWMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMWXOdlllllllllllllllllloONWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWKdllllllllllllllllllllllllllld0NMMMMMWWXXXXNWMMMMMMMMMMMMMMMMW0dlllllllllod0NMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMMMWKxollolllllllllllloONMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMXxllllllllllllllllllllllllloxKWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMW0dlllllllllokXWMMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMMMMWNOdollllllloolllldKWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMNkolllloollllooolllllllllodONWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMNkllllllolox0NMMMMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMMMMMMWXkollllllolllllox0NMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWKdlllllollllllllllllllodkKWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMW0dllllllodOXWMMMMMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMMMMMMMMWKxoolllllllllllokXWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMN0dollllllllllooddxxk0KNWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWXOdollllldOXWMMMMMMMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMMMMMMMMMMN0xolllllllllllokXWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWKxolllllodk0KXNNWWWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWNKkdollolodkXWMMMMMMMMMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMMMMMMMMMMMMNKxoolllllllllodOKNMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWXOdolldOXWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWX0xoollllodkXWMMMMMMMMMMMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMMMMMMMMMMMMMMNKkolllollllllloxOXWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWNKOx0WMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWNKOdolllllldOXWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWKOdollllllllllodx0XWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWWWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWNKOdoollllloxOXWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWX0xollollollollodxOXNWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWX0kdooollllodk0NWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWNKkdooolllllllllooxOKNWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWNKOxdollllllloxOXWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWN0kdllllllllollllodkOKNWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWWXKOkdoolllllloodOKNMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWX0kdolllllllllllllodxO0XNWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWNX0OxdollloolllloxOKNWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWX0kdoolllllllllllllooxkO0XNWWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWWNX0OkxoololllllllooxOKNWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWNK0kdoolllllllllllloooodxkO0KXNWWWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWWWNXK0Okxdoolllllollllloxk0XWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWNKOkdoollllllllloolllllloodxkkO00KXXNNWWWWWWMMMMMMMMMWWWWWWWNNXXK00Okxxdoolllllllllllloooxk0KNWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWNK0kxdoollllllllllllllllllllloodddxxxkkOOOOOOOOOOOkkkxxxdddoollllllllllllllllloodxO0XNWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWNXK0OxdooollllllllllllooolllllllllllllllllllllllllllllllllllllllllllooodkO0KNWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWNXK0OkxdooollllllllllllllllllllllllllllllllllllllllllloooddxkO0KXNWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWNNXK0OOkkxdddoooooollllllllllllllllooooooddxxkOO0KKXNWWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMWWWNNXXXKK00OOOOOOOOOOOOOOOO00KKXXXNNWWWMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMM
MMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMM
 */
