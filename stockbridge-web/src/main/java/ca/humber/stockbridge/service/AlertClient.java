package ca.humber.stockbridge.service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import java.util.*;
@Service public class AlertClient {
 private final RestTemplate rest;
 public AlertClient(){var factory=new SimpleClientHttpRequestFactory();factory.setConnectTimeout(2000);factory.setReadTimeout(3000);rest=new RestTemplate(factory);}
 @Value("${alerts.url:http://localhost:8081}") String url;
 @Value("${alerts.user:bridge}") String user;
 @Value("${alerts.password:bridge-dev-password}") String password;
 public record AlertRow(Long id,String message,String severity,String status,String createdAt){}
 public record Summary(long total,long open,long acknowledged,long resolved,long criticalOpen){}
 public record AlertResult(boolean online,List<AlertRow> data,Summary summary){}
 private HttpHeaders headers(){var h=new HttpHeaders();h.setBasicAuth(user,password);h.setContentType(MediaType.APPLICATION_JSON);return h;}
 public AlertResult fetch(){try{var rows=rest.exchange(url+"/api/alerts",HttpMethod.GET,new HttpEntity<>(headers()),AlertRow[].class).getBody();var summary=rest.exchange(url+"/api/alerts/summary",HttpMethod.GET,new HttpEntity<>(headers()),Summary.class).getBody();return new AlertResult(true,rows==null?List.of():Arrays.asList(rows),summary);}catch(RestClientException ex){return new AlertResult(false,List.of(),null);}}
 public boolean create(String message,String severity){return write(HttpMethod.POST,"",Map.of("message",message,"severity",severity,"status","OPEN"));}
 public boolean update(Long id,String message,String severity,String status){return write(HttpMethod.PUT,"/"+id,Map.of("message",message,"severity",severity,"status",status));}
 public boolean delete(Long id){return write(HttpMethod.DELETE,"/"+id,null);}
 private boolean write(HttpMethod method,String path,Object body){try{rest.exchange(url+"/api/alerts"+path,method,new HttpEntity<>(body,headers()),Void.class);return true;}catch(RestClientException ex){return false;}}
}
