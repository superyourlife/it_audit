import { PRINT_CONFIG } from '../config';
import html2canvas from 'html2canvas';
import jsPDF from 'jspdf';

export class PrintService {
  private static async generatePageImages(element: HTMLElement) {
    const canvas = await html2canvas(element, {
      scale: PRINT_CONFIG.scale,
      useCORS: true,
    });

    const contentWidth = PRINT_CONFIG.a4Width - PRINT_CONFIG.margin * 2;
    const contentHeight = PRINT_CONFIG.a4Height - PRINT_CONFIG.margin * 2;

    const scale = contentWidth / canvas.width;
    const scaledHeight = canvas.height * scale;
    const pageCount = Math.ceil(scaledHeight / contentHeight);

    const pageImages = [];
    for (let i = 0; i < pageCount; i++) {
      const sourceY = (contentHeight / scale) * i;
      const sourceHeight = Math.min(contentHeight / scale, canvas.height - sourceY);

      const pageCanvas = document.createElement("canvas");
      const ctx = pageCanvas.getContext("2d");
      pageCanvas.width = canvas.width;
      pageCanvas.height = sourceHeight;

      ctx?.drawImage(
        canvas,
        0,
        sourceY,
        canvas.width,
        sourceHeight,
        0,
        0,
        canvas.width,
        sourceHeight,
      );

      pageImages.push({
        dataUrl: pageCanvas.toDataURL(`image/${PRINT_CONFIG.imageType}`, PRINT_CONFIG.quality),
        width: contentWidth,
        height: sourceHeight * scale,
      });
    }

    return {
      pageImages,
      contentWidth,
    };
  }

  static async exportPDF(element: HTMLElement, filename: string) {
    const { pageImages } = await this.generatePageImages(element);

    const pdf = new jsPDF({
      orientation: "portrait",
      unit: "mm",
      format: "a4",
    });

    pageImages.forEach((page, index) => {
      if (index > 0) {
        pdf.addPage();
      }
      pdf.addImage(
        page.dataUrl,
        PRINT_CONFIG.imageType.toUpperCase(),
        PRINT_CONFIG.margin,
        PRINT_CONFIG.margin,
        page.width,
        page.height
      );
    });

    await pdf.save(filename);
  }

  static async print(element: HTMLElement) {
    const { pageImages, contentWidth } = await this.generatePageImages(element);
    
    const printFrame = this.createPrintFrame();
    const printDocument = printFrame.contentWindow?.document;
    
    if (printDocument) {
      this.writePrintContent(printDocument, pageImages, contentWidth);
      await this.waitForImagesAndPrint(printDocument, printFrame);
    }
  }

  private static createPrintFrame() {
    const printFrame = document.createElement("iframe");
    Object.assign(printFrame.style, {
      position: "fixed",
      right: "0",
      bottom: "0",
      width: "0",
      height: "0",
      border: "none",
    });
    document.body.appendChild(printFrame);
    return printFrame;
  }

  private static writePrintContent(doc: Document, pageImages: any[], contentWidth: number) {
    doc.write(this.getPrintTemplate(pageImages, contentWidth));
    doc.close();
  }

  private static async waitForImagesAndPrint(doc: Document, frame: HTMLIFrameElement) {
    const images = doc.getElementsByTagName("img");
    const totalImages = images.length;
    
    if (totalImages === 0) {
      this.executePrint(frame);
      return;
    }

    const loadPromises = Array.from(images).map(
      img => new Promise<void>(resolve => {
        if (img.complete) {
          loadedImages++;
          resolve();
        } else {
          img.onload = () => {
            loadedImages++;
            resolve();
          };
        }
      })
    );

    await Promise.all(loadPromises);
    this.executePrint(frame);
  }

  private static executePrint(frame: HTMLIFrameElement) {
    frame.contentWindow?.print();
    setTimeout(() => {
      document.body.removeChild(frame);
    }, 100);
  }

  private static getPrintTemplate(pageImages: any[], contentWidth: number) {
    return `
      <html>
        <head>
          <title>打印</title>
          <style>
            @page {
              size: A4;
              margin: ${PRINT_CONFIG.margin}mm;
            }
            @media print {
              @page {
                margin: ${PRINT_CONFIG.margin}mm;
              }
              body {
                margin: 0;
                padding: 0;
              }
              html {
                -webkit-print-color-adjust: exact;
              }
              @page :footer {
                display: none
              }
              @page :header {
                display: none
              }
            }
            body {
              margin: 0;
              padding: 0;
            }
            .page-break {
              page-break-after: always;
              break-after: page;
            }
            .page {
              width: ${contentWidth}mm;
              margin: 0 auto;
            }
            img {
              width: 100%;
              display: block;
            }
          </style>
        </head>
        <body>
          ${pageImages
            .map(
              (page: any, index: number) => `
              <div class="${index < pageImages.length - 1 ? "page-break" : "page"}">
                <img src="${page.dataUrl}" />
              </div>
            `
            )
            .join("")}
        </body>
      </html>
    `;
  }
}