import java.io.*;
import javax.servlet.ServletException;
import javax.servlet.http.*;
import javax.servlet.annotation.*;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
@WebServlet("/NewServlet")
@MultipartConfig
public class NewServlet extends HttpServlet {

    String FileName = "";

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");

        String selectedModel = request.getParameter("algorithm");
        Part filePart = request.getPart("file");
        String fileName = extractFileName(filePart);

        String imageUrl = "";

        int exitCode = 0;
        if (selectedModel != null && !selectedModel.isEmpty()) {
            String command = "";
            switch (selectedModel) {
                case "maskrcnn":
                    String maskrcnnimgPath = "D:\\Final_year_project\\yoloAct\\uploads" + File.separator + fileName;
                    File maskrcnnSaveDir = new File(maskrcnnimgPath);
                    filePart.write(maskrcnnimgPath);
                    command = "cd D:\\Final_year_project\\yoloAct && D: && conda activate yolact && python eval.py --trained_model=./weights/yolact_resnet50_trashcan_64_40000.pth  --score_threshold=0.5 --top_k=15 --images=./uploads:./results";
                    String pngFileName1 = convertToPNG(fileName);
                    
                    imageUrl = "D:/Final_year_project/yoloAct/results/" + pngFileName1;
                    System.out.println(pngFileName1);
                    String name = uploadResult(imageUrl, pngFileName1);
                    FileName = name;
//                     deleteAllItemsInFolder("D:\\Final_year_project\\yoloAct\\uploads");
//                    deleteAllItemsInFolder("D:\\Final_year_project\\yoloAct\\results");
                    break;

                case "yolov8":
                    String yolov8imgPath = "D:\\Final_year_project\\yolov8\\Jupyter\\images" + File.separator + fileName;
                    File yolov8SaveDir = new File(yolov8imgPath);
                    filePart.write(yolov8imgPath);
                    command = "cd D:\\Final_year_project\\yolov8\\Jupyter && D: && conda activate yolov8 && python yolov8.py ";
                    imageUrl = "C:\\Users\\hetbh\\runs\\detect\\predict" + File.separator + fileName;
                    uploadResult(imageUrl, fileName);
                    System.out.println(fileName);
                     deleteAllItemsInFolder("D:\\Final_year_project\\yolov8\\Jupyter\\images");
                    deleteAllItemsInFolder("C:\\Users\\hetbh\\runs\\detect");
                    break;

                case "yolact":
                    String yolactimgPath = "D:\\Final_year_project\\yoloAct\\uploads" + File.separator + fileName;
                    File yoloactSaveDir = new File(yolactimgPath);
                    filePart.write(yolactimgPath);
                    command = "cd D:\\Final_year_project\\yoloAct && D: && conda activate yolact && python eval.py --trained_model=./weights/yolact_resnet50_trashcan_80_50000.pth  --score_threshold=0.5 --top_k=15 --images=./uploads:./results";
                    String pngFileName = convertToPNG(fileName);
                    imageUrl = "D:\\Final_year_project\\yoloAct\\results" + File.separator + pngFileName;
                    uploadResult(imageUrl, pngFileName);
//                     String name1 = uploadResult(imageUrl, pngFileName);
//                    FileName = name1;
//                     deleteAllItemsInFolder("D:\\Final_year_project\\yoloAct\\uploads");
//                    deleteAllItemsInFolder("D:\\Final_year_project\\yoloAct\\results");
                    break;

                case "efficientdet":
//                    deleteAllItemsInFolder("D:\\Final_year_project\\efficientDet\\models\\research\\object_detection\\fine_tuned_model\\unseen_images");
//                    deleteAllItemsInFolder("D:\\Final_year_project\\efficientDet\\models\\research\\object_detection\\outputs");
                    String efficientDetimgPath = "D:\\Final_year_project\\efficientDet\\models\\research\\object_detection\\fine_tuned_model\\unseen_images" + File.separator + fileName;
                    File efficientDetSaveDir = new File(efficientDetimgPath);
                    filePart.write(efficientDetimgPath);
                    command = "cd D:\\Final_year_project\\efficientDet\\models\\research\\object_detection && d: && conda activate efficientDet && python .\\detect_from_image.py -m .\\fine_tuned_model\\saved_model -l .\\fine_tuned_model\\trash_label_map.pbtxt -i .\\fine_tuned_model\\unseen_images ";
                    String outputDirectory = "D:/Final_year_project/efficientDet/models/research/object_detection/outputs/";
                    File outputDir = new File(outputDirectory);
                    if (outputDir.exists() && outputDir.isDirectory()) {
                        File[] files = outputDir.listFiles();
                        if (files != null) {
                            for (File file : files) {
                                if (file.isFile()) {
                                    String fileName1 = file.getName();
                                    if (fileName1.toLowerCase().endsWith(".png") || fileName1.toLowerCase().endsWith(".jpg")) {
                                        String destinationPath = "D:\\netBeansProjects\\deepBlueVision\\web\\" + fileName1;
                                        try {
                                            Files.copy(file.toPath(), Paths.get(destinationPath), StandardCopyOption.REPLACE_EXISTING);
                                            System.out.println("Image copied successfully to: " + destinationPath);
                                            FileName = fileName1;
                                                    deleteAllItemsInFolder("D:\\Final_year_project\\efficientDet\\models\\research\\object_detection\\fine_tuned_model\\unseen_images");
                    deleteAllItemsInFolder("D:\\Final_year_project\\efficientDet\\models\\research\\object_detection\\outputs");
                                        } catch (IOException e) {
                                            System.err.println("Failed to copy image: " + e.getMessage());
                                        }
                                    }
                                }
                            }
                        }
                    }
                    break;

                default:
                    response.getWriter().print("Invalid model selection!");
                    return;
            }

            try {
                ProcessBuilder processBuilder = new ProcessBuilder("cmd.exe", "/c", command);
                processBuilder.redirectErrorStream(true);
                Process process = processBuilder.start();

                BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
                String line;
                while ((line = reader.readLine()) != null) {
                    System.out.println(line);
                }

                exitCode = process.waitFor();
            } catch (Exception e) {
                response.getWriter().print("Error executing command: " + e.getMessage());
            }
        } else {
            response.getWriter().print("No model selected!");
        }

        PrintWriter out = response.getWriter();
        out.println("<!DOCTYPE html>");
        out.println("<html lang=\"en\">");
        out.println("<head>");
        out.println("<meta charset=\"UTF-8\">");
        out.println("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">");
        out.println("<title>Underwater Trash Detection</title>");
        out.println("<style>");
        out.println("body {");
        out.println("    font-family: Arial, sans-serif;");
        out.println("    margin: 0;");
        out.println("    padding: 0;");
        out.println("    display: flex;");
        out.println("    justify-content: center;");
        out.println("    align-items: center;");
        out.println("    min-height: 100vh;");
        out.println("    background: linear-gradient(to bottom, #4e54c8, #8f94fb);");
        out.println("}");
        out.println(".content-box {");
        out.println("    background-color: rgba(255, 255, 255, 0.9);");
        out.println("    border-radius: 20px;");
        out.println("    padding: 40px;");
        out.println("    box-shadow: 0 4px 8px rgba(0, 0, 0, 0.2);");
        out.println("    text-align: center;");
        out.println("    animation: fadeInUp 0.5s ease;");
        out.println("    max-width: 90%;");
        out.println("}");
        out.println(".content-box:hover {");
        out.println("    transform: translateY(-5px);");
        out.println("    transition: transform 0.3s ease;");
        out.println("}");
        out.println(".result-message {");
        out.println("    font-size: 24px;");
        out.println("    font-weight: bold;");
        out.println("}");
        out.println("img {");
        out.println("    max-width: 80%;");
        out.println("    height: auto;");
        out.println("    border-radius: 20px;");
        out.println("    margin-top: 30px;");
        out.println("    animation: fadeIn 0.5s ease;");
        out.println("    box-shadow: 0 4px 8px rgba(0, 0, 0, 0.2);");
        out.println("}");
        out.println("@keyframes fadeIn {");
        out.println("    0% { opacity: 0; }");
        out.println("    100% { opacity: 1; }");
        out.println("}");
        out.println("@keyframes fadeInUp {");
        out.println("    0% { opacity: 0; transform: translateY(20px); }");
        out.println("    100% { opacity: 1; transform: translateY(0); }");
        out.println("}");
        out.println("</style>");
        out.println("</head>");
        out.println("<body>");
        out.println("<div class=\"content-box\">");
        out.println("<h2>Underwater Trash Detection</h2>");
        out.println("<img src=\"" + FileName + "\" alt=\"Detected Trash\" id=\"detectedImage\">");
        if (exitCode == 0) {
            out.println("<p class=\"result-message\">Neural network successfully detected underwater trash!</p>");
        } else {
            out.println("<p class=\"result-message\">Neural network failed to detect underwater trash!</p>");
        }
        out.println("</div>");
        // JavaScript to reload the page only once after display
        out.println("<script>");
        out.println("if (!sessionStorage.getItem('reloaded')) {");
        out.println("    sessionStorage.setItem('reloaded', 'true');");
        out.println("    setTimeout(function() { location.reload(); }, 100);"); // Reload after 5 seconds
        out.println("}");
        out.println("</script>");
        out.println("</body>");
        out.println("</html>");
    }

    private String extractFileName(Part part) {
        String contentDisp = part.getHeader("content-disposition");
        String[] items = contentDisp.split(";");
        for (String s : items) {
            if (s.trim().startsWith("filename")) {
                return s.substring(s.indexOf("=") + 2, s.length() - 1);
            }
        }
        return "";
    }

    String uploadResult(String imageUrl, String pngFileName) {
        String uploadDirectory = "D:\\netBeansProjects\\deepBlueVision\\web";

        String destinationPath = uploadDirectory + File.separator + pngFileName;
        try {
            Files.copy(Path.of(imageUrl), Path.of(destinationPath), StandardCopyOption.REPLACE_EXISTING);
            System.out.println("Image uploaded successfully to: " + destinationPath);
            return FileName = pngFileName;
        } catch (IOException e) {
            System.err.println("Failed to upload image: " + e.getMessage());
        }
        return "";
    }

    public static String convertToPNG(String fileName) {
        File file = new File(fileName);
        String name = file.getName();
        int lastDotIndex = name.lastIndexOf('.');
        if (lastDotIndex > 0) {
            String baseName = name.substring(0, lastDotIndex);
            return baseName + ".png";
        }
        return name;
    }
    private void deleteAllItemsInFolder(String folderPath) {
        File folder = new File(folderPath);
        if (folder.exists() && folder.isDirectory()) {
            File[] files = folder.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isDirectory()) {
                        deleteAllItemsInFolder(file.getAbsolutePath());
                    }
                    if (!file.delete()) {
                        System.err.println("Failed to delete file: " + file.getAbsolutePath());
                    }
                }
            }
        }
    }
}
