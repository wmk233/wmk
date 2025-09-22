import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Scanner;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.metadata.IIOMetadata;
import javax.imageio.stream.ImageInputStream;
import javax.imageio.ImageTypeSpecifier;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/**
 * 图片水印命令行程序
 * 读取图片EXIF信息中的拍摄时间，并添加水印
 */
public class ImageWatermarkApp {
    
    private static final String[] SUPPORTED_FORMATS = {"jpg", "jpeg", "png", "bmp", "gif"};
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd");
    
    // 水印位置枚举
    public enum WatermarkPosition {
        TOP_LEFT(1, "左上角"),
        TOP_CENTER(2, "顶部居中"),
        TOP_RIGHT(3, "右上角"),
        CENTER_LEFT(4, "左侧居中"),
        CENTER(5, "居中"),
        CENTER_RIGHT(6, "右侧居中"),
        BOTTOM_LEFT(7, "左下角"),
        BOTTOM_CENTER(8, "底部居中"),
        BOTTOM_RIGHT(9, "右下角");
        
        private final int code;
        private final String description;
        
        WatermarkPosition(int code, String description) {
            this.code = code;
            this.description = description;
        }
        
        public int getCode() { return code; }
        public String getDescription() { return description; }
        
        public static WatermarkPosition fromCode(int code) {
            for (WatermarkPosition pos : values()) {
                if (pos.code == code) return pos;
            }
            return BOTTOM_RIGHT; // 默认右下角
        }
    }
    
    // 水印配置类
    public static class WatermarkConfig {
        private int fontSize = 24;
        private Color color = Color.WHITE;
        private WatermarkPosition position = WatermarkPosition.BOTTOM_RIGHT;
        private int margin = 20;
        
        // Getters and Setters
        public int getFontSize() { return fontSize; }
        public void setFontSize(int fontSize) { this.fontSize = fontSize; }
        
        public Color getColor() { return color; }
        public void setColor(Color color) { this.color = color; }
        
        public WatermarkPosition getPosition() { return position; }
        public void setPosition(WatermarkPosition position) { this.position = position; }
        
        public int getMargin() { return margin; }
        public void setMargin(int margin) { this.margin = margin; }
    }
    
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        try {
            System.out.println("=== 图片水印程序 ===");
            
            // 获取图片目录路径
            String imagePath = getImagePath(scanner);
            File imageDir = new File(imagePath);
            
            if (!imageDir.exists() || !imageDir.isDirectory()) {
                System.err.println("错误：指定的路径不存在或不是目录！");
                return;
            }
            
            // 获取水印配置
            WatermarkConfig config = getWatermarkConfig(scanner);
            
            // 处理图片
            processImages(imageDir, config);
            
        } catch (Exception e) {
            System.err.println("程序执行出错：" + e.getMessage());
            e.printStackTrace();
        } finally {
            scanner.close();
        }
    }
    
    /**
     * 获取图片目录路径
     */
    private static String getImagePath(Scanner scanner) {
        System.out.print("请输入图片文件夹路径: ");
        return scanner.nextLine().trim();
    }
    
    /**
     * 获取水印配置
     */
    private static WatermarkConfig getWatermarkConfig(Scanner scanner) {
        WatermarkConfig config = new WatermarkConfig();
        
        // 设置字体大小
        System.out.print("请输入字体大小 (默认24): ");
        String fontSizeInput = scanner.nextLine().trim();
        if (!fontSizeInput.isEmpty()) {
            try {
                int fontSize = Integer.parseInt(fontSizeInput);
                if (fontSize > 0 && fontSize <= 200) {
                    config.setFontSize(fontSize);
                } else {
                    System.out.println("字体大小无效，使用默认值24");
                }
            } catch (NumberFormatException e) {
                System.out.println("字体大小格式错误，使用默认值24");
            }
        }
        
        // 设置颜色
        System.out.println("请选择字体颜色:");
        System.out.println("1. 白色 (默认)");
        System.out.println("2. 黑色");
        System.out.println("3. 红色");
        System.out.println("4. 蓝色");
        System.out.println("5. 绿色");
        System.out.print("请选择 (1-5): ");
        
        String colorInput = scanner.nextLine().trim();
        if (!colorInput.isEmpty()) {
            switch (colorInput) {
                case "1": config.setColor(Color.WHITE); break;
                case "2": config.setColor(Color.BLACK); break;
                case "3": config.setColor(Color.RED); break;
                case "4": config.setColor(Color.BLUE); break;
                case "5": config.setColor(Color.GREEN); break;
                default: System.out.println("颜色选择无效，使用默认白色");
            }
        }
        
        // 设置位置
        System.out.println("请选择水印位置:");
        for (WatermarkPosition pos : WatermarkPosition.values()) {
            System.out.println(pos.getCode() + ". " + pos.getDescription());
        }
        System.out.print("请选择 (1-9, 默认右下角): ");
        
        String positionInput = scanner.nextLine().trim();
        if (!positionInput.isEmpty()) {
            try {
                int posCode = Integer.parseInt(positionInput);
                config.setPosition(WatermarkPosition.fromCode(posCode));
            } catch (NumberFormatException e) {
                System.out.println("位置选择无效，使用默认右下角");
            }
        }
        
        return config;
    }
    
    /**
     * 处理图片目录中的所有图片
     */
    private static void processImages(File imageDir, WatermarkConfig config) throws IOException {
        // 创建输出目录
        File outputDir = new File(imageDir, imageDir.getName() + "_watermark");
        if (!outputDir.exists()) {
            outputDir.mkdirs();
        }
        
        File[] files = imageDir.listFiles();
        if (files == null || files.length == 0) {
            System.out.println("目录中没有找到文件");
            return;
        }
        
        int processedCount = 0;
        int totalCount = 0;
        
        for (File file : files) {
            if (file.isFile() && isSupportedImageFormat(file)) {
                totalCount++;
                System.out.println("处理图片: " + file.getName());
                
                try {
                    String dateText = extractDateFromExif(file);
                    if (dateText != null) {
                        processImage(file, outputDir, config, dateText);
                        processedCount++;
                        System.out.println("  ✓ 成功添加水印，日期: " + dateText);
                    } else {
                        System.out.println("  ⚠ 无法提取EXIF日期信息，跳过");
                    }
                } catch (Exception e) {
                    System.err.println("  ✗ 处理失败: " + e.getMessage());
                }
            }
        }
        
        System.out.println("\n处理完成！");
        System.out.println("总共找到图片: " + totalCount + " 张");
        System.out.println("成功处理: " + processedCount + " 张");
        System.out.println("输出目录: " + outputDir.getAbsolutePath());
    }
    
    /**
     * 检查文件是否为支持的图片格式
     */
    private static boolean isSupportedImageFormat(File file) {
        String fileName = file.getName().toLowerCase();
        for (String format : SUPPORTED_FORMATS) {
            if (fileName.endsWith("." + format)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * 从EXIF信息中提取拍摄日期
     */
    private static String extractDateFromExif(File imageFile) {
        try (ImageInputStream input = ImageIO.createImageInputStream(imageFile)) {
            ImageReader reader = ImageIO.getImageReaders(input).next();
            reader.setInput(input);
            
            IIOMetadata metadata = reader.getImageMetadata(0);
            if (metadata != null) {
                // 尝试从不同的元数据格式中提取日期
                String[] metadataFormats = metadata.getMetadataFormatNames();
                
                for (String formatName : metadataFormats) {
                    Node root = metadata.getAsTree(formatName);
                    String date = searchDateInNode(root);
                    if (date != null) {
                        return parseAndFormatDate(date);
                    }
                }
            }
            
            reader.dispose();
        } catch (Exception e) {
            System.err.println("读取EXIF信息时出错: " + e.getMessage());
        }
        
        // 如果无法从EXIF获取，使用文件修改时间
        try {
            Date fileDate = new Date(imageFile.lastModified());
            return DATE_FORMAT.format(fileDate);
        } catch (Exception e) {
            return null;
        }
    }
    
    /**
     * 在XML节点中搜索日期信息
     */
    private static String searchDateInNode(Node node) {
        if (node == null) return null;
        
        // 检查节点名称和属性
        String nodeName = node.getNodeName();
        if (nodeName != null) {
            if (nodeName.contains("DateTime") || nodeName.contains("Date") || 
                nodeName.contains("Created") || nodeName.contains("Modified")) {
                
                String nodeValue = node.getNodeValue();
                if (nodeValue != null && isDateString(nodeValue)) {
                    return nodeValue;
                }
                
                // 检查属性
                if (node.hasAttributes()) {
                    for (int i = 0; i < node.getAttributes().getLength(); i++) {
                        Node attr = node.getAttributes().item(i);
                        String attrValue = attr.getNodeValue();
                        if (attrValue != null && isDateString(attrValue)) {
                            return attrValue;
                        }
                    }
                }
            }
        }
        
        // 递归搜索子节点
        NodeList children = node.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            String result = searchDateInNode(children.item(i));
            if (result != null) return result;
        }
        
        return null;
    }
    
    /**
     * 检查字符串是否为日期格式
     */
    private static boolean isDateString(String str) {
        if (str == null || str.length() < 10) return false;
        // 简单检查是否包含日期模式 (YYYY:MM:DD 或 YYYY-MM-DD)
        return str.matches(".*\\d{4}[:-]\\d{2}[:-]\\d{2}.*");
    }
    
    /**
     * 解析并格式化日期字符串
     */
    private static String parseAndFormatDate(String dateString) {
        try {
            // 常见的EXIF日期格式: "2023:12:25 14:30:45"
            if (dateString.contains(":") && dateString.length() >= 10) {
                String datePart = dateString.substring(0, 10);
                return datePart.replace(":", "-");
            }
            
            // 如果已经是标准格式
            if (dateString.matches("\\d{4}-\\d{2}-\\d{2}")) {
                return dateString;
            }
            
            // 尝试其他解析方式
            return dateString.substring(0, Math.min(10, dateString.length()));
            
        } catch (Exception e) {
            return dateString;
        }
    }
    
    /**
     * 处理单个图片，添加水印
     */
    private static void processImage(File inputFile, File outputDir, WatermarkConfig config, String dateText) throws IOException {
        BufferedImage originalImage = ImageIO.read(inputFile);
        if (originalImage == null) {
            throw new IOException("无法读取图片文件");
        }
        
        // 创建新的图片对象用于绘制水印
        BufferedImage watermarkedImage = new BufferedImage(
            originalImage.getWidth(), 
            originalImage.getHeight(), 
            BufferedImage.TYPE_INT_RGB
        );
        
        Graphics2D g2d = watermarkedImage.createGraphics();
        
        // 绘制原始图片
        g2d.drawImage(originalImage, 0, 0, null);
        
        // 设置字体和颜色
        Font font = new Font("Microsoft YaHei", Font.BOLD, config.getFontSize());
        g2d.setFont(font);
        g2d.setColor(config.getColor());
        
        // 启用抗锯齿
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        
        // 计算文本位置
        FontMetrics fm = g2d.getFontMetrics();
        int textWidth = fm.stringWidth(dateText);
        int textHeight = fm.getHeight();
        
        Point position = calculateWatermarkPosition(
            originalImage.getWidth(), 
            originalImage.getHeight(),
            textWidth, 
            textHeight, 
            config.getPosition(), 
            config.getMargin()
        );
        
        // 绘制文本阴影 (增强可读性)
        g2d.setColor(Color.BLACK);
        g2d.drawString(dateText, position.x + 1, position.y + 1);
        
        // 绘制主文本
        g2d.setColor(config.getColor());
        g2d.drawString(dateText, position.x, position.y);
        
        g2d.dispose();
        
        // 保存图片
        String outputFileName = getOutputFileName(inputFile.getName());
        File outputFile = new File(outputDir, outputFileName);
        
        String formatName = getImageFormat(inputFile.getName());
        ImageIO.write(watermarkedImage, formatName, outputFile);
    }
    
    /**
     * 计算水印文本的位置
     */
    private static Point calculateWatermarkPosition(int imageWidth, int imageHeight, 
                                                   int textWidth, int textHeight, 
                                                   WatermarkPosition position, int margin) {
        int x, y;
        
        switch (position) {
            case TOP_LEFT:
                x = margin;
                y = margin + textHeight;
                break;
            case TOP_CENTER:
                x = (imageWidth - textWidth) / 2;
                y = margin + textHeight;
                break;
            case TOP_RIGHT:
                x = imageWidth - textWidth - margin;
                y = margin + textHeight;
                break;
            case CENTER_LEFT:
                x = margin;
                y = imageHeight / 2 + textHeight / 2;
                break;
            case CENTER:
                x = (imageWidth - textWidth) / 2;
                y = imageHeight / 2 + textHeight / 2;
                break;
            case CENTER_RIGHT:
                x = imageWidth - textWidth - margin;
                y = imageHeight / 2 + textHeight / 2;
                break;
            case BOTTOM_LEFT:
                x = margin;
                y = imageHeight - margin;
                break;
            case BOTTOM_CENTER:
                x = (imageWidth - textWidth) / 2;
                y = imageHeight - margin;
                break;
            case BOTTOM_RIGHT:
            default:
                x = imageWidth - textWidth - margin;
                y = imageHeight - margin;
                break;
        }
        
        return new Point(x, y);
    }
    
    /**
     * 获取输出文件名
     */
    private static String getOutputFileName(String originalName) {
        int dotIndex = originalName.lastIndexOf('.');
        if (dotIndex > 0) {
            String nameWithoutExt = originalName.substring(0, dotIndex);
            String extension = originalName.substring(dotIndex);
            return nameWithoutExt + "_watermark" + extension;
        }
        return originalName + "_watermark";
    }
    
    /**
     * 获取图片格式
     */
    private static String getImageFormat(String fileName) {
        String extension = fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase();
        return extension.equals("jpg") ? "jpeg" : extension;
    }
}