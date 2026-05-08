package ec.edu.uteq.microservicios.msusuarios.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired(required = false)
    private JavaMailSender mailSender;

    @Async
    public void enviarNotificacion(String destinatario, String asunto, String cuerpo) {
        if (mailSender == null) {
            System.out.println("⚠️ Email no enviado (JavaMailSender no configurado): " + destinatario);
            return;
        }
        try {
            SimpleMailMessage mensaje = new SimpleMailMessage();
            mensaje.setTo(destinatario);
            mensaje.setSubject(asunto);
            mensaje.setText(cuerpo);
            mensaje.setFrom("notificaciones@tuapp.com");
            mailSender.send(mensaje);
            System.out.println("✅ Correo enviado correctamente a: " + destinatario);
        } catch (Exception e) {
            System.err.println("❌ Error al enviar correo: " + e.getMessage());
        }
    }
}