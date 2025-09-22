import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/**
 * 创建测试图片的工具类
 */
public class CreateTestImage {
    public static void main(String[] args) {
        try {
            // 创建测试目录
            File testDir = new File("test_images");
            if (!testDir.exists()) {
                testDir.mkdirs();
            }
            
            // 创建几张测试图片
            createTestImage(testDir, "test1.jpg", "测试图片 1", Color.BLUE);
            createTestImage(testDir, "test2.png", "测试图片 2", Color.GREEN);
            createTestImage(testDir, "test3.jpg", "测试图片 3", Color.RED);
            
            System.out.println("测试图片已创建在 test_images 目录中");
            System.out.println("你可以使用这些图片来测试水印程序");
            
        } catch (Exception e) {
            System.err.println("创建测试图片时出错: " + e.getMessage());
        }
    }
    
    private static void createTestImage(File dir, String filename, String text, Color bgColor) throws Exception {
        int width = 800;
        int height = 600;
        
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = image.createGraphics();
        
        // 设置背景
        g2d.setColor(bgColor);
        g2d.fillRect(0, 0, width, height);
        
        // 绘制文本
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Microsoft YaHei", Font.BOLD, 48));
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        FontMetrics fm = g2d.getFontMetrics();
        int textWidth = fm.stringWidth(text);
        int x = (width - textWidth) / 2;
        int y = height / 2;
        
        g2d.drawString(text, x, y);
        
        // 添加一些装饰
        g2d.setStroke(new BasicStroke(5));
        g2d.setColor(Color.WHITE);
        g2d.drawRect(50, 50, width-100, height-100);
        
        g2d.dispose();
        
        // 保存图片
        File outputFile = new File(dir, filename);
        String format = filename.endsWith(".png") ? "png" : "jpeg";
        ImageIO.write(image, format, outputFile);
        
        System.out.println("已创建: " + outputFile.getAbsolutePath());
    }
}