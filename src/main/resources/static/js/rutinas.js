//Datos del registro seleccionado para eliminar
document.addEventListener('DOMContentLoaded', function () {
    const modal = document.getElementById('confirmarEliminacion');

    if (modal) {
        modal.addEventListener('show.bs.modal', function (event) {
            const boton = event.relatedTarget;

            document.getElementById('registroEliminar').value =
                    boton.getAttribute('data-bs-id');

            document.getElementById('nombreEliminar').textContent =
                    boton.getAttribute('data-bs-nombre');
        });
    }

    //Mostrar nuevamente el formulario si contiene errores
    const formulario = document.querySelector('[data-abrir="true"]');

    if (formulario) {
        bootstrap.Modal.getOrCreateInstance(formulario).show();
    }
});

//Ocultar los mensajes
setTimeout(() => {
    document.querySelectorAll('.toast')
            .forEach(aviso => aviso.classList.remove('show'));
}, 4000);