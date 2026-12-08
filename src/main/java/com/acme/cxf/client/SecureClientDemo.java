package com.acme.cxf.client;

import com.acme.cxf.api.HelloService;
import org.apache.cxf.frontend.ClientProxy;
import org.apache.cxf.ws.security.wss4j.WSS4JOutInterceptor;
import org.apache.wss4j.common.ext.WSPasswordCallback;
import javax.xml.namespace.QName;
import jakarta.xml.ws.Service;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

/** Client pour l'endpoint sécurisé (UsernameToken student/secret123). */
public class SecureClientDemo {
  public static void main(String[] args) throws Exception {
    URL wsdl = new URL("http://localhost:8080/services/hello-secure?wsdl");
    QName qname = new QName("http://api.cxf.acme.com/", "HelloService");
    HelloService port = Service.create(wsdl, qname).getPort(HelloService.class);

    Map<String, Object> outProps = new HashMap<>();
    outProps.put("action", "UsernameToken");
    outProps.put("user", "student");
    outProps.put("passwordType", "PasswordText");
    outProps.put("passwordCallbackRef", (javax.security.auth.callback.CallbackHandler) callbacks -> {
      for (var cb : callbacks) ((WSPasswordCallback) cb).setPassword("secret123");
    });
    ClientProxy.getClient(port).getOutInterceptors().add(new WSS4JOutInterceptor(outProps));

    System.out.println(port.sayHello("Karim"));
    System.out.println(port.findPersonById("P-1").getName());
  }
}
