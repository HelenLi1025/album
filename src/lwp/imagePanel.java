package lwp;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.event.ChangeEvent;

//图像面板类
@SuppressWarnings("serial")
class imagePanel extends JPanel {
    BufferedImage image;

    //设置图片面板
    public imagePanel(File imageFile) {
        setImage(imageFile);
        setBackground(Color.DARK_GRAY);
//        setSize(800, 600); // 设置面板大小
        setBounds(200,100,1000,800);//设置面板大小位置
    }

    //获取图片文件
    public Image setImage(File imageFile) {
        try {
            image = ImageIO.read(imageFile);
            ArithmeticException e = new ArithmeticException("未读取文件。");
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
        return image;
    }

    //设置图像大小
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        int width = image.getWidth();
        int height = image.getHeight();
        int w = 0;
        int h = 0;
        if (width > height) {
            w = 800;
            h = (int) (w * 1.0 / width * height);
        } else {
            h = 800;
            w = (int) (h * 1.0 / height * width);
        }
        g.drawImage(image, 500 - w / 2, 360 - h / 2, w, h, null);
    }
}