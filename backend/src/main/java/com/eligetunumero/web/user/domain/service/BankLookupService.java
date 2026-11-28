package com.eligetunumero.web.user.domain.service;

import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class BankLookupService {

    private static final Map<String, String> BANK_CODES = new HashMap<>();

    static {
        BANK_CODES.put("007", "Banco de Galicia y Buenos Aires");
        BANK_CODES.put("011", "Banco de la Nación Argentina");
        BANK_CODES.put("014", "Banco de la Provincia de Buenos Aires");
        BANK_CODES.put("015", "Industrial and Commercial Bank of China (ICBC)");
        BANK_CODES.put("016", "Citibank N.A.");
        BANK_CODES.put("017", "BBVA Banco Francés");
        BANK_CODES.put("020", "Banco de la Provincia de Córdoba");
        BANK_CODES.put("027", "Banco Supervielle");
        BANK_CODES.put("029", "Banco de la Ciudad de Buenos Aires");
        BANK_CODES.put("034", "Banco Patagonia");
        BANK_CODES.put("044", "Banco Hipotecario");
        BANK_CODES.put("045", "Banco de San Juan");
        BANK_CODES.put("060", "Banco del Tucumán");
        BANK_CODES.put("065", "Banco Municipal de Rosario");
        BANK_CODES.put("072", "Banco Santander Río");
        BANK_CODES.put("083", "Banco del Chubut");
        BANK_CODES.put("086", "Banco de Santa Cruz");
        BANK_CODES.put("093", "Banco de La Pampa");
        BANK_CODES.put("094", "Banco de Corrientes");
        BANK_CODES.put("097", "Banco Provincia del Neuquén");
        BANK_CODES.put("143", "Brubank");
        BANK_CODES.put("147", "Banco Interfinanzas");
        BANK_CODES.put("150", "HSBC Bank Argentina");
        BANK_CODES.put("158", "Banco de Corrientes");
        BANK_CODES.put("165", "Banco Julio");
        BANK_CODES.put("191", "Banco Credicoop Cooperativo");
        BANK_CODES.put("198", "Banco de Valores");
        BANK_CODES.put("247", "Banco Roela");
        BANK_CODES.put("254", "Banco Mariva");
        BANK_CODES.put("259", "Banco Itaú Argentina");
        BANK_CODES.put("266", "Banco BICE");
        BANK_CODES.put("268", "Banco Provincia de Tierra del Fuego");
        BANK_CODES.put("269", "Banco de la República Oriental del Uruguay");
        BANK_CODES.put("277", "Banco Sáenz");
        BANK_CODES.put("281", "Banco Meridian");
        BANK_CODES.put("285", "Banco Macro");
        BANK_CODES.put("299", "Banco Comafi");
        BANK_CODES.put("300", "Banco de La Rioja");
        BANK_CODES.put("301", "Banco Piano");
        BANK_CODES.put("305", "Banco Julio Sociedad Anónima");
        BANK_CODES.put("309", "Nuevo Banco de Santa Fe");
        BANK_CODES.put("310", "Banco del Sol");
        BANK_CODES.put("311", "Nuevo Banco del Chaco");
        BANK_CODES.put("312", "Banco Voii");
        BANK_CODES.put("315", "Banco de Formosa");
        BANK_CODES.put("319", "Banco CMF");
        BANK_CODES.put("321", "Banco de Santiago del Estero");
        BANK_CODES.put("322", "Banco Industrial");
        BANK_CODES.put("325", "Banco Macro Bansud");
        BANK_CODES.put("330", "Nuevo Banco de Entre Ríos");
        BANK_CODES.put("331", "Banco Cetelem Argentina");
        BANK_CODES.put("332", "Banco de Servicios Financieros");
        BANK_CODES.put("336", "Banco Bradesco Argentina");
        BANK_CODES.put("338", "Banco de Servicios y Transacciones");
        BANK_CODES.put("339", "RCI Banque");
        BANK_CODES.put("340", "BACS Banco de Crédito y Securitización");
        BANK_CODES.put("341", "Banco Mercado Pago (Mercado Libre)");
        BANK_CODES.put("384", "Wilobank");
        BANK_CODES.put("386", "Nuevo Banco de Santa Fe");
        BANK_CODES.put("389", "Banco Columbia");
        BANK_CODES.put("405", "Banco Coinag");
        BANK_CODES.put("406", "Banco Bica");
        BANK_CODES.put("407", "Banco Cofidis");
        BANK_CODES.put("408", "Banco Dino");
        BANK_CODES.put("413", "Banco Naranja X");
        BANK_CODES.put("415", "Banco Meridian");
        BANK_CODES.put("422", "Banco Mercurio");
        BANK_CODES.put("426", "Banco Bapro Mandatos y Negocios");
        BANK_CODES.put("431", "Banco Coinag");
        BANK_CODES.put("432", "Banco de Comercio");
        BANK_CODES.put("433", "Banco Credicoop");
        BANK_CODES.put("434", "Banco Banex");
        BANK_CODES.put("435", "Banco Superville");
        BANK_CODES.put("448", "Ualá (Banco Ualá)");
        BANK_CODES.put("450", "Uilo");
        BANK_CODES.put("988", "Banco Provincia (redirecciones)");
    }

    public String getBankName(String cbu) {
        if (cbu == null) {
            return "CBU inválido";
        }

        String cleanCbu = cbu.trim();

        if (cleanCbu.length() != 22 || !cleanCbu.matches("\\d{22}")) {
            return "CBU inválido: debe tener 22 dígitos numéricos";
        }

        String entityCode = cleanCbu.substring(0, 3);

        return BANK_CODES.getOrDefault(entityCode, "Banco no identificado (código: " + entityCode + ")");
    }
}
