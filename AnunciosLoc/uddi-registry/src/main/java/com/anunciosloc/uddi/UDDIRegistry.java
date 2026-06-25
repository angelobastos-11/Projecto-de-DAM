package com.anunciosloc.uddi;

import org.apache.juddi.api_v3.AccessPointType;
import org.apache.juddi.v3.client.config.UDDIClient;
import org.apache.juddi.v3.client.transport.Transport;
import org.uddi.api_v3.*;
import org.uddi.v3_service.UDDIPublicationPortType;
import org.uddi.v3_service.UDDISecurityPortType;
import java.lang.reflect.Method;

public class UDDIRegistry {

    private static final String UDDI_CONF_FILE = "uddi.xml";
    private UDDIClient uddiClient;
    private String authToken;

    public UDDIRegistry() {
        try {
            // Inicializa o cliente UDDI com base no ficheiro de configuração
            uddiClient = new UDDIClient(UDDI_CONF_FILE);
        } catch (Exception e) {
            System.err.println("Erro ao inicializar cliente UDDI: " + e.getMessage());
        }
    }

    /**
     * Regista um serviço no UDDI
     */
    public void registerService(String serviceName, String serviceUrl) {
        try {
            // 1. Obter transporte e portas de comunicação
            Transport transport = uddiClient.getTransport("default");

            // Segurança funciona estavelmente com getUDDISecurityService
            UDDISecurityPortType security = transport.getUDDISecurityService();

            // RESOLUÇÃO DEFINITIVA PARA O PUBLISH: Descoberta dinâmica do método no JAR
            UDDIPublicationPortType publish = null;
            for (Method method : transport.getClass().getMethods()) {
                if (method.getReturnType().equals(UDDIPublicationPortType.class) && method.getParameterCount() == 0) {
                    publish = (UDDIPublicationPortType) method.invoke(transport);
                    break;
                }
            }

            if (publish == null) {
                throw new IllegalStateException("Não foi possível encontrar o serviço de publicação no jUDDI Transport.");
            }

            // 2. Autenticação (credenciais padrão do jUDDI)
            GetAuthToken getAuthToken = new GetAuthToken();
            getAuthToken.setUserID("uddiadmin");
            getAuthToken.setCred("da_password1");
            AuthToken token = security.getAuthToken(getAuthToken);
            authToken = token.getAuthInfo();

            // 3. Criar a Entidade de Negócio (BusinessEntity) se necessário
            BusinessEntity myBus = new BusinessEntity();
            myBus.getName().add(new Name("AnunciosLocBusiness", "pt"));

            SaveBusiness sb = new SaveBusiness();
            sb.getBusinessEntity().add(myBus);
            sb.setAuthInfo(authToken);
            BusinessDetail bd = publish.saveBusiness(sb);
            String businessKey = bd.getBusinessEntity().get(0).getBusinessKey();

            // 4. Criar o Serviço
            BusinessService myService = new BusinessService();
            myService.setBusinessKey(businessKey);
            myService.getName().add(new Name(serviceName, "pt"));

            // 5. Configurar o Binding (Onde o serviço está localizado fisicamente)
            BindingTemplate myBinding = new BindingTemplate();
            AccessPoint accessPoint = new AccessPoint();
            accessPoint.setUseType(AccessPointType.WSDL_DEPLOYMENT.toString());
            accessPoint.setValue(serviceUrl);
            myBinding.setAccessPoint(accessPoint);

            BindingTemplates myBindings = new BindingTemplates();
            myBindings.getBindingTemplate().add(myBinding);
            myService.setBindingTemplates(myBindings);

            // 6. Guardar o Serviço
            SaveService ss = new SaveService();
            ss.getBusinessService().add(myService);
            ss.setAuthInfo(authToken);
            publish.saveService(ss);

            System.out.println("[UDDI] Serviço '" + serviceName + "' registado com sucesso em: " + serviceUrl);

        } catch (Exception e) {
            System.err.println("[UDDI ERROR] Falha ao registar serviço: " + e.getMessage());
            e.printStackTrace();
        }
    }
}