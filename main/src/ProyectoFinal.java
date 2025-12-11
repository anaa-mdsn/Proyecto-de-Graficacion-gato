import com.jogamp.opengl.GL2;
import com.jogamp.opengl.GLAutoDrawable;
import com.jogamp.opengl.GLEventListener;
import com.jogamp.opengl.awt.GLJPanel;
import com.jogamp.opengl.glu.GLU;
import com.jogamp.opengl.util.FPSAnimator;
import com.jogamp.opengl.util.texture.Texture;
import com.jogamp.opengl.util.texture.TextureIO;
import com.jogamp.opengl.GLProfile;
import com.jogamp.opengl.GLCapabilities;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.io.File;
import javax.swing.JFrame;

public class ProyectoFinal extends JFrame implements GLEventListener, KeyListener {

    private GLU glu;
    
    //  rotación y camara
    private float rotacionX = 0.0f;
    private float rotacionY = 0.0f;
    private float camaraX = 0.0f;
    private float camaraY = 3.0f; 
    private float camaraZ = 10.0f; 

    // animación
    private float anguloCaminata = 0.0f; 

    // Texturas
    private Texture texturaPiel;
    private Texture texturaNariz;
    private Texture texturaOjo;
    private Texture texturaSuelo;

    // lámpara
    private float[] posicionLuz = {0.0f, 4.0f, 0.0f, 1.0f};

    public ProyectoFinal() {
        setTitle("Proyecto Final:)");
        setSize(800, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        GLProfile profile = GLProfile.getDefault();
        GLCapabilities capabilities = new GLCapabilities(profile);
        GLJPanel panel = new GLJPanel(capabilities); 
        
        panel.addGLEventListener(this);
        panel.addKeyListener(this);
        panel.setFocusable(true);
        panel.requestFocusInWindow();
        
        this.add(panel);
        
        FPSAnimator animator = new FPSAnimator(panel, 60);
        animator.start();
    }

    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            ProyectoFinal ventana = new ProyectoFinal();
            ventana.setVisible(true);
        });
    }

    @Override
    public void init(GLAutoDrawable drawable) {
        GL2 gl = drawable.getGL().getGL2();
        glu = new GLU();
        
        gl.glClearColor(0.1f, 0.1f, 0.1f, 1.0f); 
        gl.glEnable(GL2.GL_DEPTH_TEST);
        gl.glEnable(GL2.GL_NORMALIZE); 

        // Configuración Luces
        gl.glEnable(GL2.GL_LIGHTING);
        gl.glEnable(GL2.GL_LIGHT0);

        // Luz Ambiental 
        float[] luzAmbiental = {0.4f, 0.4f, 0.4f, 1.0f};
        gl.glLightfv(GL2.GL_LIGHT0, GL2.GL_AMBIENT, luzAmbiental, 0);

        float[] luzBlanca = {1.0f, 1.0f, 1.0f, 1.0f};
        gl.glLightfv(GL2.GL_LIGHT0, GL2.GL_DIFFUSE, luzBlanca, 0);
        gl.glLightfv(GL2.GL_LIGHT0, GL2.GL_SPECULAR, luzBlanca, 0);

        float[] matSpecular = {0.3f, 0.3f, 0.3f, 1.0f};
        float[] matShininess = {20.0f};
        gl.glMaterialfv(GL2.GL_FRONT, GL2.GL_SPECULAR, matSpecular, 0);
        gl.glMaterialfv(GL2.GL_FRONT, GL2.GL_SHININESS, matShininess, 0);

        gl.glEnable(GL2.GL_BLEND);
        gl.glBlendFunc(GL2.GL_SRC_ALPHA, GL2.GL_ONE_MINUS_SRC_ALPHA);

        try {
            texturaPiel = cargarTextura("piel.jpg");
            texturaNariz = cargarTextura("nariz.jpg");
            texturaOjo = cargarTextura("ojo.jpg");
            texturaSuelo = cargarTextura("suelo.jpg"); 
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
    
    private Texture cargarTextura(String nombreArchivo) {
        try {
            File archivo = new File(nombreArchivo);
            if (archivo.exists()) return TextureIO.newTexture(archivo, true);
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    @Override
    public void display(GLAutoDrawable drawable) {
        GL2 gl = drawable.getGL().getGL2();
        gl.glClear(GL2.GL_COLOR_BUFFER_BIT | GL2.GL_DEPTH_BUFFER_BIT);
        gl.glLoadIdentity();
        
        // 1. CAMARA
        glu.gluLookAt(camaraX, camaraY, camaraZ,  0, 0, 0,  0, 1, 0); 

        // 2. LUZ
        posicionLuz[0] = (float)Math.sin(anguloCaminata * 0.05f) * 4.0f; 
        gl.glLightfv(GL2.GL_LIGHT0, GL2.GL_POSITION, posicionLuz, 0);

        // ESCENARIO

        // lampara 
        gl.glPushMatrix();
            gl.glTranslatef(posicionLuz[0], posicionLuz[1], posicionLuz[2]); 
            gl.glScalef(0.2f, 0.2f, 0.2f);
            gl.glDisable(GL2.GL_LIGHTING); 
            gl.glColor3f(1.0f, 1.0f, 0.8f); 
            dibujarCubo(gl, null);
            gl.glEnable(GL2.GL_LIGHTING); 
        gl.glPopMatrix();

        // Suelo 
        gl.glPushMatrix();
            gl.glTranslatef(0.0f, -2.5f, 0.0f); 
            gl.glScalef(30.0f, 0.1f, 30.0f);      
            dibujarCubo(gl, texturaSuelo);
        gl.glPopMatrix();

        // 3. GATO Y SOMBRA
        gl.glPushMatrix(); 
            gl.glRotatef(rotacionX, 1.0f, 0.0f, 0.0f);
            gl.glRotatef(rotacionY, 0.0f, 1.0f, 0.0f);

            //  DIBUJAR EL GATO REAL
            dibujarGatoCompleto(gl, true); 

            // DIBUJAR LA SOMBRA
            gl.glDisable(GL2.GL_LIGHTING); 
            gl.glDisable(GL2.GL_DEPTH_TEST); 
            
            gl.glPushMatrix();
              
                float[] planoSuelo = {0.0f, 1.0f, 0.0f, 2.4f};
                
                float[] sombraMatriz = generarMatrizSombra(posicionLuz, planoSuelo);
                gl.glMultMatrixf(sombraMatriz, 0); 
                
                gl.glColor4f(0.0f, 0.0f, 0.0f, 0.5f); 
                dibujarGatoCompleto(gl, false); 
                
            gl.glPopMatrix();
            
            gl.glEnable(GL2.GL_DEPTH_TEST);
            gl.glEnable(GL2.GL_LIGHTING);
            
        gl.glPopMatrix(); 

        anguloCaminata += 0.1f;
    }
    
    private void dibujarGatoCompleto(GL2 gl, boolean usarTexturas) {
        Texture piel = usarTexturas ? texturaPiel : null;
        Texture nariz = usarTexturas ? texturaNariz : null;
        Texture ojo = usarTexturas ? texturaOjo : null;

        // CABEZA 
        gl.glPushMatrix();
            gl.glTranslatef(0.0f, 0.5f, 0.0f); 
            
            gl.glPushMatrix(); // Base Cabeza
                gl.glScalef(1.1f, 0.9f, 0.9f); 
                dibujarCubo(gl, piel);
            gl.glPopMatrix();
            
            gl.glPushMatrix(); // Orejas
                gl.glTranslatef(-0.6f, 1.1f, 0.0f);
                gl.glScalef(0.4f, 0.6f, 0.4f);
                dibujarPiramide(gl, piel);
            gl.glPopMatrix();
            gl.glPushMatrix(); 
                gl.glTranslatef(0.6f, 1.1f, 0.0f);
                gl.glScalef(0.4f, 0.6f, 0.4f);
                dibujarPiramide(gl, piel);
            gl.glPopMatrix();
            
            gl.glPushMatrix(); // Cara
                gl.glTranslatef(0.0f, -0.1f, 0.91f); 
                gl.glScalef(0.4f, 0.3f, 0.2f);
                dibujarCubo(gl, nariz);
            gl.glPopMatrix();
            gl.glPushMatrix();//ojos 
                gl.glTranslatef(-0.5f, 0.2f, 0.91f); 
                gl.glScalef(0.5f, 0.5f, 1.0f);       
                dibujarDisco(gl, ojo);
            gl.glPopMatrix();
            gl.glPushMatrix(); 
                gl.glTranslatef(0.5f, 0.2f, 0.91f); 
                gl.glScalef(0.5f, 0.5f, 1.0f);    
                dibujarDisco(gl, ojo);
            gl.glPopMatrix();
        gl.glPopMatrix(); 

        //CUERPO 
        gl.glPushMatrix();
            gl.glTranslatef(0.0f, -0.2f, -1.8f); 
            gl.glScalef(0.9f, 0.8f, 1.8f);       
            dibujarCubo(gl, piel);
        gl.glPopMatrix();

        // PATAS 
        float oscilacion = (float)Math.sin(anguloCaminata) * 20.0f;
        dibujarPata(gl, -0.6f, -1.5f, -0.5f, oscilacion, piel);
        dibujarPata(gl, 0.6f, -1.5f, -0.5f, -oscilacion, piel);
        dibujarPata(gl, -0.6f, -1.5f, -3.0f, -oscilacion, piel);
        dibujarPata(gl, 0.6f, -1.5f, -3.0f, oscilacion, piel);
    }
    
    //MATRIZ DE SOMBRA
    private float[] generarMatrizSombra(float[] L, float[] P) {
        float[] matriz = new float[16];
        float dot = P[0]*L[0] + P[1]*L[1] + P[2]*L[2] + P[3]*L[3];

        matriz[0] = dot - L[0] * P[0];
        matriz[4] = 0.0f - L[0] * P[1];
        matriz[8] = 0.0f - L[0] * P[2];
        matriz[12] = 0.0f - L[0] * P[3];

        matriz[1] = 0.0f - L[1] * P[0];
        matriz[5] = dot - L[1] * P[1];
        matriz[9] = 0.0f - L[1] * P[2];
        matriz[13] = 0.0f - L[1] * P[3];

        matriz[2] = 0.0f - L[2] * P[0];
        matriz[6] = 0.0f - L[2] * P[1];
        matriz[10] = dot - L[2] * P[2];
        matriz[14] = 0.0f - L[2] * P[3];

        matriz[3] = 0.0f - L[3] * P[0];
        matriz[7] = 0.0f - L[3] * P[1];
        matriz[11] = 0.0f - L[3] * P[2];
        matriz[15] = dot - L[3] * P[3];

        return matriz;
    }

    @Override
    public void reshape(GLAutoDrawable drawable, int x, int y, int width, int height) {
        GL2 gl = drawable.getGL().getGL2();
        if (height <= 0) height = 1;
        float aspect = (float) width / height;
        gl.glViewport(0, 0, width, height);
        gl.glMatrixMode(GL2.GL_PROJECTION);
        gl.glLoadIdentity();
        glu.gluPerspective(45.0, aspect, 1.0, 40.0); 
        gl.glMatrixMode(GL2.GL_MODELVIEW);
        gl.glLoadIdentity();
    }
    @Override public void dispose(GLAutoDrawable drawable) { }

    //HERRAMIENTAS
    private void dibujarCubo(GL2 gl, Texture texturaUsar) {
        if (texturaUsar != null) {
            texturaUsar.enable(gl);
            texturaUsar.bind(gl);
            gl.glColor3f(1.0f, 1.0f, 1.0f);
        } 
        gl.glBegin(GL2.GL_QUADS);
            gl.glNormal3f(0.0f, 0.0f, 1.0f);
            gl.glTexCoord2f(0.0f, 0.0f); gl.glVertex3f(-1.0f, -1.0f, 1.0f);
            gl.glTexCoord2f(1.0f, 0.0f); gl.glVertex3f(1.0f, -1.0f, 1.0f);
            gl.glTexCoord2f(1.0f, 1.0f); gl.glVertex3f(1.0f, 1.0f, 1.0f);
            gl.glTexCoord2f(0.0f, 1.0f); gl.glVertex3f(-1.0f, 1.0f, 1.0f);
            gl.glNormal3f(0.0f, 0.0f, -1.0f);
            gl.glTexCoord2f(1.0f, 0.0f); gl.glVertex3f(-1.0f, -1.0f, -1.0f);
            gl.glTexCoord2f(1.0f, 1.0f); gl.glVertex3f(-1.0f, 1.0f, -1.0f);
            gl.glTexCoord2f(0.0f, 1.0f); gl.glVertex3f(1.0f, 1.0f, -1.0f);
            gl.glTexCoord2f(0.0f, 0.0f); gl.glVertex3f(1.0f, -1.0f, -1.0f);
            gl.glNormal3f(0.0f, 1.0f, 0.0f);
            gl.glTexCoord2f(0.0f, 1.0f); gl.glVertex3f(-1.0f, 1.0f, -1.0f);
            gl.glTexCoord2f(0.0f, 0.0f); gl.glVertex3f(-1.0f, 1.0f, 1.0f);
            gl.glTexCoord2f(1.0f, 0.0f); gl.glVertex3f(1.0f, 1.0f, 1.0f);
            gl.glTexCoord2f(1.0f, 1.0f); gl.glVertex3f(1.0f, 1.0f, -1.0f);
            gl.glNormal3f(0.0f, -1.0f, 0.0f);
            gl.glTexCoord2f(1.0f, 1.0f); gl.glVertex3f(-1.0f, -1.0f, -1.0f);
            gl.glTexCoord2f(0.0f, 1.0f); gl.glVertex3f(1.0f, -1.0f, -1.0f);
            gl.glTexCoord2f(0.0f, 0.0f); gl.glVertex3f(1.0f, -1.0f, 1.0f);
            gl.glTexCoord2f(1.0f, 0.0f); gl.glVertex3f(-1.0f, -1.0f, 1.0f);
            gl.glNormal3f(1.0f, 0.0f, 0.0f);
            gl.glTexCoord2f(1.0f, 0.0f); gl.glVertex3f(1.0f, -1.0f, -1.0f);
            gl.glTexCoord2f(1.0f, 1.0f); gl.glVertex3f(1.0f, 1.0f, -1.0f);
            gl.glTexCoord2f(0.0f, 1.0f); gl.glVertex3f(1.0f, 1.0f, 1.0f);
            gl.glTexCoord2f(0.0f, 0.0f); gl.glVertex3f(1.0f, -1.0f, 1.0f);
            gl.glNormal3f(-1.0f, 0.0f, 0.0f);
            gl.glTexCoord2f(0.0f, 0.0f); gl.glVertex3f(-1.0f, -1.0f, -1.0f);
            gl.glTexCoord2f(1.0f, 0.0f); gl.glVertex3f(-1.0f, -1.0f, 1.0f);
            gl.glTexCoord2f(1.0f, 1.0f); gl.glVertex3f(-1.0f, 1.0f, 1.0f);
            gl.glTexCoord2f(0.0f, 1.0f); gl.glVertex3f(-1.0f, 1.0f, -1.0f);
        gl.glEnd();
        if (texturaUsar != null) texturaUsar.disable(gl);
    }

    private void dibujarPiramide(GL2 gl, Texture texturaUsar) {
        if (texturaUsar != null) {
            texturaUsar.enable(gl);
            texturaUsar.bind(gl);
            gl.glColor3f(1.0f, 1.0f, 1.0f);
        }
        gl.glBegin(GL2.GL_TRIANGLES);
            gl.glNormal3f(0.0f, 0.5f, 1.0f);
            gl.glTexCoord2f(0.5f, 1.0f); gl.glVertex3f(0.0f, 1.0f, 0.0f);   
            gl.glTexCoord2f(0.0f, 0.0f); gl.glVertex3f(-1.0f, -1.0f, 1.0f); 
            gl.glTexCoord2f(1.0f, 0.0f); gl.glVertex3f(1.0f, -1.0f, 1.0f);  
            gl.glNormal3f(1.0f, 0.5f, 0.0f);
            gl.glTexCoord2f(0.5f, 1.0f); gl.glVertex3f(0.0f, 1.0f, 0.0f);
            gl.glTexCoord2f(0.0f, 0.0f); gl.glVertex3f(1.0f, -1.0f, 1.0f);
            gl.glTexCoord2f(1.0f, 0.0f); gl.glVertex3f(1.0f, -1.0f, -1.0f);
            gl.glNormal3f(0.0f, 0.5f, -1.0f);
            gl.glTexCoord2f(0.5f, 1.0f); gl.glVertex3f(0.0f, 1.0f, 0.0f);
            gl.glTexCoord2f(0.0f, 0.0f); gl.glVertex3f(1.0f, -1.0f, -1.0f);
            gl.glTexCoord2f(1.0f, 0.0f); gl.glVertex3f(-1.0f, -1.0f, -1.0f);
            gl.glNormal3f(-1.0f, 0.5f, 0.0f);
            gl.glTexCoord2f(0.5f, 1.0f); gl.glVertex3f(0.0f, 1.0f, 0.0f);
            gl.glTexCoord2f(0.0f, 0.0f); gl.glVertex3f(-1.0f, -1.0f, -1.0f);
            gl.glTexCoord2f(1.0f, 0.0f); gl.glVertex3f(-1.0f, -1.0f, 1.0f);
        gl.glEnd();
        gl.glBegin(GL2.GL_QUADS);
            gl.glNormal3f(0.0f, -1.0f, 0.0f);
            gl.glTexCoord2f(0.0f, 0.0f); gl.glVertex3f(-1.0f, -1.0f, 1.0f);
            gl.glTexCoord2f(1.0f, 0.0f); gl.glVertex3f(1.0f, -1.0f, 1.0f);
            gl.glTexCoord2f(1.0f, 1.0f); gl.glVertex3f(1.0f, -1.0f, -1.0f);
            gl.glTexCoord2f(0.0f, 1.0f); gl.glVertex3f(-1.0f, -1.0f, -1.0f);
        gl.glEnd();
        if (texturaUsar != null) texturaUsar.disable(gl);
    }

    private void dibujarDisco(GL2 gl, Texture texturaUsar) {
        if (texturaUsar != null) {
            texturaUsar.enable(gl);
            texturaUsar.bind(gl);
            gl.glColor3f(1.0f, 1.0f, 1.0f);
        }
        gl.glBegin(GL2.GL_TRIANGLE_FAN);
            gl.glNormal3f(0.0f, 0.0f, 1.0f);
            gl.glTexCoord2f(0.5f, 0.5f); gl.glVertex3f(0.0f, 0.0f, 0.0f); 
            for(int i = 0; i <= 360; i+=10) {
                double angulo = Math.toRadians(i);
                float x = (float)Math.cos(angulo);
                float y = (float)Math.sin(angulo);
                float tx = (x + 1.0f) / 2.0f;
                float ty = (y + 1.0f) / 2.0f;
                gl.glTexCoord2f(tx, ty);
                gl.glVertex3f(x, y, 0.0f);
            }
        gl.glEnd();
        if (texturaUsar != null) texturaUsar.disable(gl);
    }
    
    private void dibujarPata(GL2 gl, float x, float y, float z, float anguloGiro, Texture texturaUsar) {
        gl.glPushMatrix();
            gl.glTranslatef(x, y, z); 
            gl.glRotatef(anguloGiro, 1.0f, 0.0f, 0.0f); 
            gl.glTranslatef(0.0f, -0.6f, 0.0f); 
            gl.glScalef(0.2f, 0.8f, 0.2f);
            dibujarCubo(gl, texturaUsar);
        gl.glPopMatrix();
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();
        if (key == KeyEvent.VK_LEFT) rotacionY -= 5.0f;
        if (key == KeyEvent.VK_RIGHT) rotacionY += 5.0f;
        if (key == KeyEvent.VK_UP) rotacionX -= 5.0f;
        if (key == KeyEvent.VK_DOWN) rotacionX += 5.0f;
        if (key == KeyEvent.VK_D) camaraX += 0.2f;
        if (key == KeyEvent.VK_A) camaraX -= 0.2f;
        if (key == KeyEvent.VK_W) camaraY += 0.2f;
        if (key == KeyEvent.VK_S) camaraY -= 0.2f;
        if (key == KeyEvent.VK_E) camaraZ -= 0.2f;
        if (key == KeyEvent.VK_Q) camaraZ += 0.2f;
    }
    @Override public void keyTyped(KeyEvent e) { }
    @Override public void keyReleased(KeyEvent e) { }
}