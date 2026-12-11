import org.apache.pdfbox.Loader;
import org.apache.pdfbox.rendering.PDFRenderer;
import java.nio.file.*;
import java.io.File;
import javax.imageio.ImageIO;

/** Documentation QA: rasterize all report pages with the already-used PDFBox dependency. */
class RenderPdf {
    public static void main(String[] args) throws Exception {
        Path directory=Path.of(args[1]);Files.createDirectories(directory);
        try(var document=Loader.loadPDF(new File(args[0]))){
            var renderer=new PDFRenderer(document);
            for(int page=0;page<document.getNumberOfPages();page++)ImageIO.write(renderer.renderImageWithDPI(page,110),"png",directory.resolve("page-"+(page+1)+".png").toFile());
            System.out.println("Rendered "+document.getNumberOfPages()+" pages for visual inspection.");
        }
    }
}
