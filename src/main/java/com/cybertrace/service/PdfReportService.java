package com.cybertrace.service;
import com.cybertrace.model.ScanResult;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.springframework.stereotype.Service;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
@Service
public class PdfReportService {
 public byte[] create(ScanResult scan)throws IOException{
  try(PDDocument doc=new PDDocument();ByteArrayOutputStream out=new ByteArrayOutputStream()){
   PDPage page=new PDPage();doc.addPage(page);
   try(PDPageContentStream cs=new PDPageContentStream(doc,page)){
    var font=new PDType1Font(Standard14Fonts.FontName.HELVETICA);
    var bold=new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
    float y=750;
    y=line(cs,bold,18,55,y,"CyberTrace - Investigation Report");
    y-=12;y=line(cs,font,10,55,y,"Generated: "+LocalDateTime.now());
    y-=22;y=line(cs,bold,12,55,y,"Scan details");
    y-=16;y=line(cs,font,10,55,y,"Scan ID: "+scan.getId());
    y-=15;y=line(cs,font,10,55,y,"Type: "+scan.getScanType());
    y-=15;y=line(cs,font,10,55,y,"Submitted by: "+scan.getSubmittedBy());
    y-=15;y=line(cs,font,10,55,y,"Risk: "+scan.getRiskLevel()+" ("+scan.getRiskScore()+"/100)");
    y-=24;y=line(cs,bold,12,55,y,"Analyzed content");
    y-=16;y=paragraph(cs,font,10,55,y,scan.getInputValue()==null?"":scan.getInputValue());
    y-=15;y=line(cs,bold,12,55,y,"Findings");
    y-=16;y=paragraph(cs,font,10,55,y,scan.getReasons()==null?"No reasons recorded":scan.getReasons());
    y-=22;line(cs,font,9,55,y,"Automated analysis is advisory and does not prove that content is safe or malicious.");
   }
   doc.save(out);return out.toByteArray();
  }
 }
 private float line(PDPageContentStream cs,org.apache.pdfbox.pdmodel.font.PDFont f,int size,float x,float y,String t)throws IOException{
  cs.beginText();cs.setFont(f,size);cs.newLineAtOffset(x,y);cs.showText(clean(t));cs.endText();return y;
 }
 private float paragraph(PDPageContentStream cs,org.apache.pdfbox.pdmodel.font.PDFont f,int size,float x,float y,String text)throws IOException{
  String clean=clean(text);for(String part:clean.split("\\n")){int max=95;for(int i=0;i<part.length();i+=max){cs.beginText();cs.setFont(f,size);cs.newLineAtOffset(x,y);cs.showText(part.substring(i,Math.min(part.length(),i+max)));cs.endText();y-=14;}}
  return y;
 }
 private String clean(String s){return s.replaceAll("[^\\x20-\\x7E]","?");}
}
