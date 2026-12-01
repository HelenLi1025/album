package lwp;

import javazoom.jl.decoder.JavaLayerException;
import javazoom.jl.player.Player;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;

//主窗口类
@SuppressWarnings("serial")
public class myWindow extends JFrame {
    private JComboBox<File> selectBox;//图像下拉选择框
    private JPanel selectPanel;//下拉框选择面板
    private JButton selectFiledButton;//选择文件按钮
    private JButton previousButton;//上一张按钮
    private JButton nextButton;//下一张按钮
    private JButton startButton;//播放按钮
    private JButton stopButton;//停止按钮
    private imagePanel imagePanel;//图像面板
    private File[] imageFiles;//图像文件数组
    private File file;//图像文件
    private int current=0;//当前图像索引
    musicPlay musicPlay;

    public myWindow(){
        super("相册");
        init();
    }

    //窗口初始化
    private void init(){
//        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
//        setSize(1000,800);//设置主窗口大小
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setBounds(200,100,1000,800);//设置面板大小位置
        setResizable(false);

        //窗口关闭监听器
        addWindowListener(new WindowAdapter(){
            @Override
            public void windowClosing(WindowEvent e) {
                int option=JOptionPane.showConfirmDialog(myWindow.this, "确定退出系统? ", "提示 ",JOptionPane.YES_NO_OPTION);
                if(option==JOptionPane.YES_OPTION) {
                    if (e.getWindow() == myWindow.this) {
                        System.exit(0);
                    } else {
                        return;
                    }
                }
            }
        });

        file=getCatalogue();
        if(file==null){
            System.out.println("未读取文件。");
            System.exit(0);
        }else {
            fileFilter(file);
        }

        JPanel panel=new JPanel();
        add(panel,BorderLayout.NORTH);

        //下拉选择框
        selectPanel=new JPanel();//下拉选择框面板
        panel.add(selectPanel,BorderLayout.CENTER);
        selectBox=new JComboBox<>(imageFiles);//下拉选择框
        selectPanel.add(selectBox);//将选择框添加到面板中
        selectBox.addItemListener(new selectListener());//选择监听器

        //选择文件按钮
        selectFiledButton=new JButton("选择文件");
        panel.add(selectFiledButton,BorderLayout.WEST);
        selectFiledButton.addActionListener(new buttonListener());

//        //设置大小滑动条
//        slider=new JSlider(1,20,10);//设置最小值，最大值和默认值
//        slider.setMajorTickSpacing(1);//设置主刻度相距间隔
//        slider.setPaintTicks(true);//绘制主刻度
//        slider.setSnapToTicks(true);//设置滑动条值解析为最靠近主刻度的值
//        slider.setSize(200,30);
//        //设置监听器
//        slider.addChangeListener(new ChangeListener() {
//            @Override
//            public void stateChanged(ChangeEvent e) {
//                percent=slider.getValue()/10;
//            }
//        });
//        //添加大小滑动条到工具栏
//        panel.add(new JLabel("大小"));
//        panel.add(slider);

        //图像面板
        imagePanel=new imagePanel(imageFiles[current]);
        add(imagePanel,BorderLayout.CENTER);

        //上下选择按钮
        JPanel buttonPanel=new JPanel();
        add(buttonPanel,BorderLayout.SOUTH);

        previousButton=new JButton("上一张");
        nextButton=new JButton("下一张");
        buttonPanel.add(previousButton);
        buttonPanel.add(nextButton);
        previousButton.addActionListener(new buttonListener());//按钮监听器
        nextButton.addActionListener(new buttonListener());

        startButton=new JButton("播放");
        stopButton=new JButton("暂停");
        buttonPanel.add(startButton);
        buttonPanel.add(stopButton);
        startButton.addActionListener(new buttonListener());
        stopButton.addActionListener(new buttonListener());
    }

    //根据当前图像索引更改显示的图像
    private void changeImage(int current) {
        imagePanel.setImage((imageFiles[current]));
        imagePanel.repaint();
    }

    //选择目录，获取目录下文件
    private File getCatalogue() {
        ObjectInputStream inputStream;
        JFileChooser fileChooser=new JFileChooser();
        fileChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        int result=fileChooser.showOpenDialog(this);
        File file=fileChooser.getSelectedFile();
        return file;
    }

    //文件筛选器
    private void fileFilter(File file){
        //筛选jpg文件
        imageFiles=file.listFiles(new FileFilter() {
            @Override
            public boolean accept(File pathname) {
                String fileName=pathname.getName();
                return fileName.endsWith(".jpg");
            }
        });

        if(imageFiles.length<=0){
            System.out.println("未读取到图片文件。");
            System.exit(0);//退出系统
        }
    }

    //选择监听器，监听ItemEvent事件
    class selectListener implements ItemListener {

        @Override
        public void itemStateChanged(ItemEvent e) {
            if(e.getStateChange()==ItemEvent.SELECTED){
                current=selectBox.getSelectedIndex();//获取图像索引
                changeImage(current);
            }
        }
    }

    //按钮监听器
    class buttonListener implements ActionListener{

        @Override
        public void actionPerformed(ActionEvent e) {
            int n=imageFiles.length;
            if (e.getSource() == nextButton) {
                current=(current+1)%n;
            }else if(e.getSource()==previousButton){
                current=(n+current-1)%n;
            } else if (e.getSource()==selectFiledButton) {
                file = getCatalogue();
                if (file == null) {
                    System.out.println("未读取文件。");
                    System.exit(0);
                } else {
                    fileFilter(file);
                }

                System.out.println(imageFiles.length);

                changeImage(0);
            } else if (e.getSource()==startButton) {
                musicPlay=new musicPlay("It's 6pm but I miss u already (Remix).mp3");
                musicPlay.start();
            } else if (e.getSource()==stopButton) {
                try {
                    musicPlay.close();
                    musicPlay=null;
                } catch (FileNotFoundException ex) {
                    throw new RuntimeException(ex);
                } catch (JavaLayerException ex) {
                    throw new RuntimeException(ex);
                }
            }

            selectBox.setSelectedIndex(current);
        }
    }

    //音乐播放器线程
    class musicPlay extends Thread {
        Player player;
        String music;
        public musicPlay(String file) {
            this.music = file;
        }

        public void run() {
            try {
                play();
            } catch (FileNotFoundException | JavaLayerException e) {
                e.printStackTrace();
            }
        }
        public void play() throws FileNotFoundException, JavaLayerException {
            BufferedInputStream buffer = new BufferedInputStream(new FileInputStream(music));
            player = new Player(buffer);
            player.play();
        }

        public void close() throws FileNotFoundException,JavaLayerException{
            player.close();
        }
    }
}
