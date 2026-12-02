package util;

public class Catalogos {

    public static final String[] TIPOS_DOCUMENTO = {
        "Contrato", "Informe", "Acta", "Procedimiento", "Política"
    };

    public static final String[] ESTADOS_DOCUMENTO = {
        "Borrador", "En Revisión", "Observado", "Publicado", "Obsoleto"
    };

    public static final String[] AREAS = {
        "Gerencia", "Legal", "Operaciones", "Recursos Humanos", "Sistemas", "Finanzas"
    };

    public static final String[] PRIORIDADES = {
        "Alta", "Media", "Baja"
    };

    public static final String[] RESPONSABLES = {
        "Ana Torres", "Carlos Mendoza", "Lucía Paredes", "Jorge Salazar", "Elena Ríos"
    };

    public static int obtenerPesoPrioridad(String prioridad) {
        if (prioridad == null) {
            return 3;
        }
        return switch (prioridad) {
            case "Alta" -> 1;
            case "Media" -> 2;
            default -> 3;
        };
    }

    public static boolean existeEnCatalogo(String valor, String[] catalogo) {
        if (valor == null || catalogo == null) {
            return false;
        }
        for (String item : catalogo) {
            if (item.equals(valor)) {
                return true;
            }
        }
        return false;
    }
}
