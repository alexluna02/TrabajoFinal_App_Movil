package com.example.deberbimestral;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class QrCodeParser {

    /**
     * Clase estática para contener los datos extraídos del código QR.
     */
    public static class QrData {
        public final String nombreCliente;
        public final String telefono;
        public final String direccion;

        public QrData(String nombreCliente, String telefono, String direccion) {
            this.nombreCliente = nombreCliente;
            this.telefono = telefono;
            this.direccion = direccion;
        }

        @NonNull
        @Override
        public String toString() {
            return "Cliente: " + nombreCliente + ", Teléfono: " + telefono + ", Dirección: " + direccion;
        }
    }

    /**
     * Procesa el texto de un código QR para extraer los datos del cliente.
     * El formato esperado es: CLIENTE=[Nombre]|TEL=[Telefono]|DIR=[Direccion]
     *
     * @param qrText El texto crudo obtenido del scanner de ML Kit.
     * @return Un objeto QrData con la información parseada, o null si el formato no es válido.
     */
    @Nullable
    public static QrData parseQrData(String qrText) {
        if (qrText == null || qrText.isEmpty()) {
            return null;
        }

        // Expresión regular corregida para que coincida con el formato KEY=VALUE
        final Pattern pattern = Pattern.compile("CLIENTE=(.*)\\|TEL=(.*)\\|DIR=(.*)");
        final Matcher matcher = pattern.matcher(qrText);

        if (matcher.find()) {
            // Los grupos de captura empiezan en 1
            String nombre = matcher.group(1) != null ? matcher.group(1).trim() : "";
            String telefono = matcher.group(2) != null ? matcher.group(2).trim() : "";
            String direccion = matcher.group(3) != null ? matcher.group(3).trim() : "";
            return new QrData(nombre, telefono, direccion);
        }

        return null; // Retorna null si el texto no coincide con el patrón
    }
}
