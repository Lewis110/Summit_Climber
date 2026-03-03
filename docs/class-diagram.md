# Class Diagram

```mermaid
classDiagram

    class JPanel {
        <<external>>
    }

    class KeyListener {
        <<interface>>
        <<external>>
    }

    class MainWindow {
        -JFrame frame$
        -Model gameworld$
        -Viewer canvas$
        -KeyListener Controller
        -int TargetFPS$
        -boolean startGame$
        -JLabel BackgroundImageForStartMenu
        +MainWindow()
        +main(String[] args)$ void
        -gameloop()$ void
    }

    class Model {
        -GameObject Player1
        -GameObject Player2
        -Controller controller
        -CopyOnWriteArrayList~GameObject~ EnemiesList
        -CopyOnWriteArrayList~GameObject~ BulletList
        -ArrayList~Platform~ platforms
        -boolean tutorialFinished
        -int Score
        -float gravity
        -float jumpStrength
        -int floorLevel
        -int totalDistanceClimbed
        -int enemiesKilled
        -int scorePenalty
        -boolean twoPlayerMode
        -boolean modeSelected
        -boolean player2InBubble
        -String dif
        -boolean endGame
        -GameObject boss
        -boolean bossSpawned
        -boolean bossFightActive
        -boolean victory
        -boolean gameLost
        -boolean dialogueActive
        -int dialogueIndex
        -boolean dialogueKeyReleased
        -int fireballCooldown
        -int fireballsFired
        -int bossRestTimer
        -String[] bossDialogue
        +Model()
        +gamelogic() void
        +getPlayer1() GameObject
        +getPlayer2() GameObject
        +getEnemies() CopyOnWriteArrayList~GameObject~
        +getBullets() CopyOnWriteArrayList~GameObject~
        +getScore() int
        +getPlatforms() ArrayList~Platform~
        +getTotalDistanceClimbed() int
        +getController() Controller
        +isPlayer2InBubble() boolean
        +isTwoPlayerMode() boolean
        +isModeSelected() boolean
        +getTutorialFinished() boolean
        +setTutorialFinished(boolean) void
        +getDif() String
        +setDif(String) void
        +getEndGame() boolean
        +setEndGame(boolean) void
        +getBoss() GameObject
        +isBossFightActive() boolean
        +isDialogueActive() boolean
        +getDialogueIndex() int
        +getBossDialogue() String[]
        +isVictory() boolean
        +isGameLost() boolean
        +getVictoryMessage() String
        +isBossResting() boolean
        -checkModeSelection() void
        -checkDifSelection() void
        -gameLogic() void
        -enemyLogic() void
        -bulletLogic() void
        -playerLogic(GameObject) void
        -checkPlayer2Bubble() void
        -bubbleLogic(GameObject) void
        -applyCameraScroll(GameObject, GameObject) void
        -performSlash(GameObject) void
        -enemyAttack(GameObject, GameObject) void
        -bossLogic() void
        -fireballLogic() void
        -bossAttack(GameObject, GameObject) void
        -playerCollision(GameObject, GameObject) void
        -spawnPlatforms() void
        -resetGame() void
    }

    class Viewer {
        -long CurrentAnimationTime
        -BufferedImage playerSheetHero
        -BufferedImage playerSheetPenguin
        -BufferedImage spikeSheet
        -BufferedImage platformTile
        -BufferedImage backgroundImage
        -BufferedImage mountainImage
        -BufferedImage necroSheet
        -BufferedImage bubbleImage
        -BufferedImage fireballImage
        -boolean tutorialFinished
        ~Model gameworld
        +Viewer(Model)
        +Viewer(LayoutManager)
        +Viewer(boolean)
        +Viewer(LayoutManager, boolean)
        +updateview() void
        +paintComponent(Graphics) void
        -drawBackground(Graphics) void
        -drawBullet(int, int, int, int, String, Graphics) void
        -drawPlatforms(Graphics) void
        -drawPlayer(BufferedImage, GameObject, Graphics) void
        -drawSprite(GameObject, Image, Graphics, boolean) void
        -drawDifSelection(Graphics) void
        -drawModeSelection(Graphics) void
        -drawTutorial(Graphics, boolean) void
        -drawTrackers(Graphics) void
        -drawDialogue(Graphics) void
        -drawBossHealthBar(Graphics) void
        -drawVictoryScreen(Graphics) void
        -drawDefeatScreen(Graphics) void
    }

    class Controller {
        -boolean KeyAPressed$
        -boolean KeyDPressed$
        -boolean keyCPressed$
        -boolean KeySpacePressed$
        -boolean KeyMPressed$
        -boolean KeySlashPressed$
        -boolean KeyLPressed$
        -boolean KeyBracketPressed$
        -HashMap~Character-Boolean~ keysPressed$
        -Controller instance$
        +Controller()
        +getInstance()$ Controller
        +keyTyped(KeyEvent) void
        +keyPressed(KeyEvent) void
        +keyReleased(KeyEvent) void
        +isKeyPressed(char) boolean
        +setKeyPressed(char, boolean) void
        +isKeyAPressed() boolean
        +setKeyAPressed(boolean) void
        +isKeyDPressed() boolean
        +setKeyDPressed(boolean) void
        +isKeySpacePressed() boolean
        +setKeySpacePressed(boolean) void
        +isKeyMPressed() boolean
        +setKeyMPressed(boolean) void
        +isKeyLPressed() boolean
        +setKeyLPressed(boolean) void
        +isKeyBracketPressed() boolean
        +setKeyBracketPressed(boolean) void
        +isKeSlashPressed() boolean
        +setKeySlashPressed(boolean) void
        +isKeyCPressed()$ boolean
        +setKeyCPressed(boolean)$ void
    }

    class GameObject {
        -Point3f centre
        -int width
        -int height
        -boolean hasTextured
        -String textureLocation
        -String blanktexture
        -boolean onPlatform
        -boolean leftTracker
        -float velocityY
        -boolean isWalking
        -Platform platform
        -int currentVelocityX
        -int jumpsRemaining
        -boolean facingLeft
        -float knockbackX
        -int hitCooldown
        -int health
        -int punchCooldown
        -char leftKey
        -char rightKey
        -char jumpKey
        -char attackKey
        -int spriteW
        -int spriteH
        +GameObject()
        +GameObject(String, int, int, Point3f)
        +getCentre() Point3f
        +setCentre(Point3f) void
        +getWidth() int
        +getHeight() int
        +getTexture() String
        +getOnPlatform() boolean
        +setOnPlatform(boolean) void
        +getLeftTracker() boolean
        +setLeftTracker(boolean) void
        +getVelocityY() float
        +setVelocityY(float) void
        +isWalking() boolean
        +setWalking(boolean) void
        +getCurrentVelocityX() int
        +setCurrentVelocityX(int) void
        +getJumpsRemaining() int
        +setJumpsRemaining(int) void
        +isFacingLeft() boolean
        +setFacingLeft(boolean) void
        +getKnockbackX() float
        +setKnockbackX(float) void
        +getHitCooldown() int
        +setHitCooldown(int) void
        +getLeftKey() char
        +setLeftKey(char) void
        +getRightKey() char
        +setRightKey(char) void
        +getJumpKey() char
        +setJumpKey(char) void
        +getAttackKey() char
        +setAttackKey(char) void
        +getSpriteW() int
        +setSpriteW(int) void
        +getSpriteH() int
        +setSpriteH(int) void
        +getPlatform() Platform
        +setPlatform(Platform) void
        +getHealth() int
        +setHealth(int) void
        +getPunchCooldown() int
        +setPunchCooldown(int) void
    }

    class Point3f {
        -float x
        -float y
        -float z
        -int boundary
        +Point3f()
        +Point3f(float, float, float)
        +getPostion(int) float
        +toString() String
        +PlusVector(Vector3f) Point3f
        +MinusVector(Vector3f) Point3f
        +MinusPoint(Point3f) Vector3f
        +ApplyVector(Vector3f) void
        +getX() float
        +setX(float) void
        +getY() float
        +setY(float) void
        +getZ() float
        +setZ(float) void
        -setBoundary(int) void
        -CheckBoundary(float) float
    }

    class Vector3f {
        -float x
        -float y
        -float z
        +Vector3f()
        +Vector3f(float, float, float)
        +PlusVector(Vector3f) Vector3f
        +MinusVector(Vector3f) Vector3f
        +PlusPoint(Point3f) Point3f
        +byScalar(float) Vector3f
        +NegateVector() Vector3f
        +length() float
        +Normal() Vector3f
        +dot(Vector3f) float
        +cross(Vector3f) Vector3f
        +getX() float
        +setX(float) void
        +getY() float
        +setY(float) void
        +getZ() float
        +setZ(float) void
    }

    class Platform {
        +int x
        +int y
        +int width
        +int height
        +GameObject assignedEnemy
        +Platform(int, int, int, int, GameObject)
    }

    class UnitTests {
        +CheckFrameRate(long, long, int)$ void
    }

    %% Inheritance and implementation
    Viewer --|> JPanel : extends
    Controller ..|> KeyListener : implements

    %% MainWindow relationships
    MainWindow --> Model : creates
    MainWindow --> Viewer : creates
    MainWindow --> Controller : uses
    MainWindow --> UnitTests : uses

    %% Model relationships
    Model --> Controller : uses singleton
    Model "1" *-- "2" GameObject : players
    Model "1" *-- "*" GameObject : enemies and bullets
    Model "1" *-- "*" Platform : platforms
    Viewer --> Model : reads state

    %% Viewer rendering targets
    Viewer --> GameObject : renders
    Viewer --> Platform : renders

    %% GameObject composition
    GameObject --> Point3f : contains centre
    GameObject --> Platform : current platform

    %% Platform back-reference
    Platform --> GameObject : assignedEnemy

    %% Math utility cross-references
    Point3f --> Vector3f : math operations
    Vector3f --> Point3f : math operations
```
