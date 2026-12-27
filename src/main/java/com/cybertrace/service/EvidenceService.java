package com.cybertrace.service;
import com.cybertrace.model.Evidence;
import com.cybertrace.model.EvidenceEvent;
import com.cybertrace.repository.EvidenceRepository;
import com.cybertrace.repository.EvidenceEventRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.UUID;
@Service
public class EvidenceService {
 private final EvidenceRepository repo; private final EvidenceEventRepository events; private final Path dir;
 public EvidenceService(EvidenceRepository r,EvidenceEventRepository events,@Value("${cybertrace.upload-dir:uploads}")String path)throws Exception{
  repo=r;this.events=events;dir=Paths.get(path).toAbsolutePath().normalize();Files.createDirectories(dir);
 }
 public Evidence save(MultipartFile file,String user)throws Exception{
  if(file.isEmpty())throw new IllegalArgumentException("Choose a non-empty file");
  if(file.getSize()>15L*1024*1024)throw new IllegalArgumentException("Maximum file size is 15 MB");
  String stored=UUID.randomUUID().toString();Path target=dir.resolve(stored).normalize();
  if(!target.startsWith(dir))throw new SecurityException("Invalid path");
  byte[] bytes=file.getBytes();Files.write(target,bytes,StandardOpenOption.CREATE_NEW);
  String hash=sha256(bytes);
  Evidence e=new Evidence();e.setOriginalName(file.getOriginalFilename()==null?"evidence":Paths.get(file.getOriginalFilename()).getFileName().toString());
  e.setStoredName(stored);e.setSha256(hash);e.setSizeBytes(file.getSize());e.setUploadedBy(user);e=repo.save(e);
  events.save(new EvidenceEvent(e.getId(),user,"UPLOADED","Evidence stored and SHA-256 calculated",hash));
  return e;
 }
 public boolean verify(Evidence e,String actor)throws Exception{
  Path file=dir.resolve(e.getStoredName()).normalize();
  boolean valid=file.startsWith(dir)&&Files.exists(file)&&sha256(Files.readAllBytes(file)).equalsIgnoreCase(e.getSha256());
  events.save(new EvidenceEvent(e.getId(),actor,"INTEGRITY_CHECK",valid?"SHA-256 matches stored value":"SHA-256 mismatch or file missing",e.getSha256()));
  return valid;
 }
 private String sha256(byte[] bytes)throws Exception{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));}
}
