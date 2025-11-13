import java.util.*;

public class Particula {
    private Float m;
    private Float q;
    private Float x;
    private Float y;
    private Float z;
    private Float vx;
    private Float vy;
    private Float vz;
    private Float ax;
    private Float ay;
    private Float az;
    private ArrayList<Float> a;

    public Particula (Float m, Float q, Float x,Float y, Float z, Float vx, Float vy, Float vz) {
        this.m = m;
        this.q = q;
        this.x = x;
        this.y = y;
        this.z = z;
        this.vx = vx;
        this.vy = vy;
        this.vz = vz;
    }

    public ArrayList<Float> Fuerza (Float Fx, Float Fy, Float Fz, Float Ex, Float Ey, Float Ez, Float Bx, Float By, Float Bz) {
        ax = (Fx + this.q*(Ex + this.vy*Bz-this.vz*By))/this.m;
        ay = (Fy + this.q*(Ey + this.vz*Bx-this.vx*Bz))/this.m;
        az = (Fz + this.q*(Ez + this.vx*By-this.vy*Bx))/this.m;

        a = new ArrayList<Float>();
        a.add(ax);
        a.add(ay);
        a.add(az);

        return a;
    }

    public static void main(String[] args) {

        Particula particula = new Particula(1.0F,1.0F, 0F, 1F, -1F, 5F, -1F, 2F);

        ArrayList<Float> A = particula.Fuerza(2F, 4F, 5F, 1F,0F,0F, 0F, 0F, 1F);
        System.out.println(A);

    }
}