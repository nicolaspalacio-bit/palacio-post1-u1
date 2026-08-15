package com.patrones.u1;

/**
 * Responsable únicamente de notificar al cliente por correo.
 * Aplica SRP: su única razón para cambiar es una modificación en la
 * forma de enviar notificaciones (por ejemplo, cambiar de consola a
 * un proveedor real de correo como SMTP o SendGrid).
 */
public class EmailNotifier {

    public void sendConfirmation(String email, String orderId) {
        System.out.println("[EMAIL] Enviando a " + email
                + " confirmación de orden " + orderId);
    }
}
