package com.anunciosloc.uddi;

import org.apache.juddi.api_v3.*;
import org.apache.juddi.v3.client.UDDIClient;
import org.apache.juddi.v3.client.config.UDDIClientContainer;
import org.apache.juddi.v3.client.transport.Transport;
import org.uddi.api_v3.*;
import org.uddi.v3_service.UDDIInquiryPortType;
import org.uddi.v3_service.UDDIPublicationPortType;

import java.util.*;

public class UDDIRegistry {

    private static final String UDDI_URL = "http://localhost:8080/juddi";
    private static final String UDDI_KEY = "uddi:anunciosloc";

    private Transport transport;
    private UDDIPublicationPortType publisher;
    private UDDIInquiryPortType inquirer;

    public UDDIRegistry() throws Exception {
        // Configuração básica do jUDDI (embedded)
        System.setProperty("juddi.node.url", UDDI_URL);

        // Inicializar cliente
        UDDIClient client = new UDDIClient("juddi-client-config.xml");
        transport = client.getTransport();
        publisher = transport.getUDDIPublicationService();
        inquirer = transport.getUDDIInquiryService();

        System.out.println("[UDDI] Registry iniciado em " + UDDI_URL);
    }

    public void publicarInfraestrutura(String id, String nome, String url) throws Exception {
        BusinessEntity businessEntity = new BusinessEntity();
        businessEntity.setBusinessKey(UDDI_KEY + ":" + id);
        businessEntity.setName(new ArrayList<>());
        businessEntity.getName().add(new Name(nome, "pt"));

        BusinessService service = new BusinessService();
        service.setServiceKey(UDDI_KEY + ":service:" + id);
        service.setName(new ArrayList<>());
        service.getName().add(new Name("Infrastructure_" + id, "pt"));

        BindingTemplate binding = new BindingTemplate();
        binding.setAccessPoint(new AccessPoint());
        binding.getAccessPoint().setValue(url);
        binding.getAccessPoint().setUseType("endPoint");

        service.getBindingTemplates().add(binding);
        businessEntity.getBusinessServices().add(service);

        // Publicar
        SaveBusiness saveBusiness = new SaveBusiness();
        saveBusiness.getBusinessEntity().add(businessEntity);
        publisher.saveBusiness(saveBusiness);

        System.out.println("[UDDI] Infraestrutura publicada: " + nome + " -> " + url);
    }

    public List<InfraestruturaRegistada> listarInfraestruturas() throws Exception {
        List<InfraestruturaRegistada> resultado = new ArrayList<>();

        FindBusiness findBusiness = new FindBusiness();
        findBusiness.setFindQualifiers(new FindQualifiers());
        findBusiness.getFindQualifiers().getFindQualifier().add("approximateMatch");
        findBusiness.setName(new Name("Infrastructure_%", "pt"));

        BusinessList businessList = inquirer.findBusiness(findBusiness);

        if (businessList.getBusinessInfos() != null) {
            for (BusinessInfo businessInfo : businessList.getBusinessInfos().getBusinessInfo()) {
                for (BusinessServiceInfo serviceInfo : businessInfo.getServiceInfos().getServiceInfo()) {
                    GetServiceDetail getServiceDetail = new GetServiceDetail();
                    getServiceDetail.getServiceKey().add(serviceInfo.getServiceKey());
                    ServiceDetail serviceDetail = inquirer.getServiceDetail(getServiceDetail);

                    for (BusinessService service : serviceDetail.getBusinessService()) {
                        for (BindingTemplate binding : service.getBindingTemplates()) {
                            String url = binding.getAccessPoint().getValue();
                            String id = businessInfo.getBusinessKey().replace(UDDI_KEY + ":", "");
                            resultado.add(new InfraestruturaRegistada(id, businessInfo.getName().get(0).getValue(), url));
                        }
                    }
                }
            }
        }

        return resultado;
    }

    public void removerInfraestrutura(String id) throws Exception {
        DeleteBusiness deleteBusiness = new DeleteBusiness();
        deleteBusiness.getBusinessKey().add(UDDI_KEY + ":" + id);
        publisher.deleteBusiness(deleteBusiness);
        System.out.println("[UDDI] Infraestrutura removida: " + id);
    }

    public static class InfraestruturaRegistada {
        private String id;
        private String nome;
        private String url;

        public InfraestruturaRegistada(String id, String nome, String url) {
            this.id = id;
            this.nome = nome;
            this.url = url;
        }

        public String getId() { return id; }
        public String getNome() { return nome; }
        public String getUrl() { return url; }
    }
    //Consultar Infraestrutura
    public String lookupService(String serviceName) throws Exception {
        Transport transport = uddiClient.getTransport("default");
        UDDIInquiryPortType inquiry = transport.getUDDIInquiryService();

        // Criar critério de busca pelo nome
        FindService fs = new FindService();
        fs.getName().add(new Name(serviceName));

        // Procurar
        ServiceList results = inquiry.findService(fs);

        if (results.getServiceInfos() == null || results.getServiceInfos().getServiceInfo().isEmpty()) {
            throw new Exception("Serviço não encontrado no UDDI: " + serviceName);
        }

        // Obter detalhes do primeiro serviço encontrado
        GetServiceDetail gsd = new GetServiceDetail();
        gsd.getServiceKey().add(results.getServiceInfos().getServiceInfo().get(0).getServiceKey());
        ServiceDetail sd = inquiry.getServiceDetail(gsd);

        // Retornar a URL (Access Point)
        return sd.getBusinessService().get(0)
                .getBindingTemplates().getBindingTemplate().get(0)
                .getAccessPoint().getValue();
    }
}