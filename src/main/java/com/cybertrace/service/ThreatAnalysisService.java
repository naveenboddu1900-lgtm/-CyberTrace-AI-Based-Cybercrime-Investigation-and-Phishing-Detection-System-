package com.cybertrace.service;
import org.springframework.stereotype.Service; import java.net.URI; import java.util.*;
@Service public class ThreatAnalysisService {
 public record Analysis(int score,String level,List<String> reasons){}
 public Analysis url(String raw){
  List<String> r=new ArrayList<>(); int s=0; String v=raw==null?"":raw.trim().toLowerCase(Locale.ROOT);
  if(v.isBlank())return new Analysis(0,"LOW",List.of("No URL supplied"));
  try{URI u=URI.create(v.contains("://")?v:"https://"+v);String host=u.getHost();
   if(host==null){s+=35;r.add("URL host could not be parsed");}
   if("http".equalsIgnoreCase(u.getScheme())){s+=20;r.add("Uses unencrypted HTTP");}
   if(host!=null){if(host.matches("\\d{1,3}(\\.\\d{1,3}){3}")){s+=25;r.add("Uses an IP address instead of a domain");}
    if(host.startsWith("xn--")||host.contains(".xn--")){s+=20;r.add("Internationalized/punycode domain");}
    if(host.split("\\.").length>4){s+=10;r.add("Unusually deep subdomain structure");}}
   if(v.contains("@")){s+=20;r.add("Contains an @ symbol that can obscure the destination");}
   if(v.contains("login")||v.contains("verify")||v.contains("password")||v.contains("secure")){s+=15;r.add("Contains a login or credential-related term");}
   if(v.contains("bit.ly")||v.contains("tinyurl")||v.contains("t.co")){s+=15;r.add("Uses a URL-shortening service");}
   if(v.matches(".*https?://.*https?://.*")){s+=15;r.add("Contains multiple URL schemes");}
  }catch(Exception e){s+=30;r.add("Malformed URL structure");}
  s=Math.min(100,s); if(r.isEmpty())r.add("No obvious heuristic indicators found; this does not prove the URL is safe");
  return new Analysis(s,s>=60?"HIGH":s>=30?"MEDIUM":"LOW",r);
 }
 public Analysis email(String raw){
  String v=raw==null?"":raw.toLowerCase(Locale.ROOT); List<String> r=new ArrayList<>();int s=0;
  String[] urgent={"urgent","immediately","within 24 hours","suspended","verify your account","act now","final warning"};
  for(String w:urgent)if(v.contains(w)){s+=12;r.add("Urgency or pressure language: "+w);}
  if(v.contains("http://")||v.contains("https://")){s+=20;r.add("Contains a clickable web link");}
  if(v.contains("password")||v.contains("otp")||v.contains("bank")||v.contains("credit card")){s+=15;r.add("Requests or mentions sensitive credentials/financial data");}
  if(v.contains("dear customer")||v.contains("dear user")||v.contains("valued customer")){s+=10;r.add("Generic greeting may indicate bulk impersonation");}
  if(v.contains("gift card")||v.contains("wire transfer")||v.contains("payment")){s+=15;r.add("Payment or transfer language detected");}
  s=Math.min(100,s);if(r.isEmpty())r.add("No obvious phishing indicators found; manual verification is still recommended");
  return new Analysis(s,s>=60?"HIGH":s>=30?"MEDIUM":"LOW",r);
 }
}
