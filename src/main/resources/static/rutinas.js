// Cargar los datos de la cita para cancelacion

document.addEventListener('DOMContentLoaded', function () {

    const confirmarCancelarModal =
            document.getElementById('confirmarCancelarModal');

    if (confirmarCancelarModal) {

        confirmarCancelarModal.addEventListener(
                'show.bs.modal', function (event) {

            const button = event.relatedTarget;

            document.getElementById('modalIdCita').value =
                    button.getAttribute('data-bs-id');

            document.getElementById('modalDescripcionCita').textContent =
                    button.getAttribute('data-bs-descripcion');

        });
    }
});