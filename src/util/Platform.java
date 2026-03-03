package util;
//Lewis Stenson, 24236096
import util.GameObject;

public class Platform {
    public int x, y, width, height;
    public GameObject assignedEnemy;

    public Platform(int x, int y, int width, int height, GameObject assignedEnemy) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.assignedEnemy = assignedEnemy;
    }
    
}