package com.jcaa.udec.collections.domain.port.out;

import com.jcaa.udec.collections.domain.core.model.CorreoNotificacion;

public interface EmailSenderPort {
    void enviar(CorreoNotificacion correo);
}
