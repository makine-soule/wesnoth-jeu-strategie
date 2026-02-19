package model.entities;

public class Coordonnees {
    private int x;
    private int y;

    public Coordonnees(int x, int y){
        this.x = x;
        this.y = y;    
    }

    /*Getters et Setters*/

    public void setCordX(int x){
        this.x = x;
    }

    public int getCordX(){
        return this.x;
    }


    public void setCordY(int y){
        this.y = y;
    }

    public int getCordY(){
        return this.y;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Coordonnees other = (Coordonnees) obj;
        return x == other.x && y == other.y;
    }

    @Override
    public int hashCode() {
        int result = 17;
        result = 31 * result + x;
        result = 31 * result + y;
        return result;
    }


    @Override
    public String toString() {
        return "Coordonnees{" +
                "x=" + x +
                ", y=" + y +
                '}';
    }
}
