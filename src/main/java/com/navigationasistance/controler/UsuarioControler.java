package com.navigationasistance.controler;

import com.navigationasistance.modelo.Usuario;
import com.navigationasistance.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/usuarios")
public class UsuarioControler {
	@Autowired
	private UsuarioService service;

	public UsuarioControler() {
	}
    // muestra todos los usuario
	@GetMapping("/listar")
	public ResponseEntity<List<Usuario>> listar() {
		try {
			List<Usuario> lista = service.listar();
			return new ResponseEntity<>(lista, HttpStatus.OK);
		} catch (Exception e) {
			return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@GetMapping("/listarGrupo/{grupoId}")
	public ResponseEntity<List<Usuario>> listarGrupo(@PathVariable String grupoId) {
		try {
			List<Usuario> lista = service.listarGrupo(grupoId);
			return new ResponseEntity<>(lista, HttpStatus.OK);
		} catch (Exception e) {
			return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	// muestra los usuarios de un rol (el rol siempre en mayúscula)
	@GetMapping("/rol/{rol}")
	public ResponseEntity<List<Usuario>> listarRol(@PathVariable String rol) {
		try {
			List<Usuario> lista = service.listarRol(rol.trim().toUpperCase());
			return new ResponseEntity<>(lista, HttpStatus.OK);
		} catch (Exception e) {
			return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@GetMapping("/listar/{idSolicitante}")
	public ResponseEntity<?> listarConRol(@PathVariable String idSolicitante) {
		Usuario solicitante = service.listarId(idSolicitante);

		if (!"ADMINISTRADOR".equalsIgnoreCase(solicitante.getRol())) {
			return new ResponseEntity<>("Acceso no autorizado", HttpStatus.FORBIDDEN);
		}

		List<Usuario> lista = service.listar();
		return new ResponseEntity<>(lista, HttpStatus.OK);
	}

	@GetMapping("/listarId/{id}")
	public ResponseEntity<Usuario> listarId(@PathVariable String id) {
		try {
			Usuario usuario = service.listarId(id);
			if (usuario != null) {
				return new ResponseEntity<>(usuario, HttpStatus.OK);
			} else {
				return new ResponseEntity<>(HttpStatus.NOT_FOUND);
			}
		} catch (Exception e) {
			return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@GetMapping("/getUsuarioByEmail/{email}")
	public ResponseEntity<Usuario> getUsuarioByEmail(@PathVariable String email) {
		try {
			Usuario usuario = service.getUsuarioByEmail(email);
			if (usuario != null) {
				return new ResponseEntity<>(usuario, HttpStatus.OK);
			} else {
				return new ResponseEntity<>(HttpStatus.NOT_FOUND);
			}
		} catch (Exception e) {
			return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}


	@PostMapping("/agregar")
	public String addUsuario(@RequestBody Usuario u, Model model) { //save(@RequestBody Persona p,Model model)
		int id = service.addUsuario(u);
		if (id == 0) {
			return "No se pudo Regsitrar!";
		}
		return "Se registró con éxito!";
	}

	@PostMapping("/actualizar/{id}")
	public String save(@RequestBody Usuario u, @PathVariable String id, Model model) {
		u.setId(id);
		int r = service.updUsuario(u);
		if (r == 0) {
			return "No se pudo Actualizar!";
		}
		return "Se actualizó con éxito!";
	}

	@PostMapping("/cambiarPassword/{id}")
	public String cambiarPassword(@RequestBody Usuario u, @PathVariable String id, Model model) {
		u.setId(id);
		int r = service.cambiarPassword(u);
		if (r == 0) {
			return "Error al actualizar contraseña!";
		}
		return "Contraseña actualizada";
	}

	// cambio de contraseña por el propio usuario (verifica la contraseña actual)
	@PutMapping("/{id}/password")
	public ResponseEntity<?> actualizarPassword(
			@PathVariable String id,
			@RequestBody Map<String, String> body) {

		String passwordActual = body.get("passwordActual");
		String passwordNueva = body.get("passwordNueva");

		if (passwordActual == null || passwordNueva == null || passwordNueva.trim().isEmpty()) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body("Debe indicar la contraseña actual y la nueva");
		}

		try {
			if (service.login(id, passwordActual) == null) {
				return ResponseEntity.status(HttpStatus.FORBIDDEN)
						.body("Usuario o contraseña actual incorrectos");
			}

			Usuario u = new Usuario();
			u.setId(id);
			u.setPassword(passwordNueva);

			if (service.cambiarPassword(u) == 1) {
				return ResponseEntity.ok("Contraseña actualizada correctamente");
			} else {
				return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
						.body("No se pudo actualizar la contraseña");
			}
		} catch (Exception e) {
			return new ResponseEntity<>("Error al actualizar la contraseña", HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	// cambio de rol, solo permitido a un ADMINISTRADOR (el rol siempre en mayúscula)
	@PutMapping("/{id}/rol")
	public ResponseEntity<?> actualizarRol(
			@PathVariable String id,
			@RequestBody Map<String, String> body) {

		String idSolicitante = body.get("idSolicitante");
		String rol = body.get("rol");

		if (idSolicitante == null || rol == null || rol.trim().isEmpty()) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body("Debe indicar el solicitante y el rol");
		}

		try {
			Usuario solicitante;
			try {
				solicitante = service.listarId(idSolicitante);
			} catch (EmptyResultDataAccessException e) {
				solicitante = null;
			}

			if (solicitante == null || !"ADMINISTRADOR".equalsIgnoreCase(solicitante.getRol())) {
				return ResponseEntity.status(HttpStatus.FORBIDDEN)
						.body("Acceso no autorizado");
			}

			if (service.actualizarRol(id, rol.trim().toUpperCase()) == 1) {
				return ResponseEntity.ok("Rol actualizado correctamente");
			} else {
				return ResponseEntity.status(HttpStatus.NOT_FOUND)
						.body("Usuario no encontrado");
			}
		} catch (Exception e) {
			return new ResponseEntity<>("Error al actualizar el rol", HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@DeleteMapping("/eliminar/{id}")
	public String delete(@PathVariable String id, Model model) {
		int r = service.delUsuario(id);
		if (r == 0) {
			return "Registro No Eliminado!";
		}
		return "Registro Eliminado!";
	}

	@GetMapping("/login/{id}/{password}")
	public ResponseEntity<Usuario> login(
			@PathVariable String id,
			@PathVariable String password) {

		try {
			Usuario usuario = service.listarId(id);

			if (usuario == null) {
				return new ResponseEntity<>(HttpStatus.NOT_FOUND); // usuario inexistente
			}

			// Comparación directa para la solución rápida
			if (usuario.getPassword() != null && usuario.getPassword().equals(password)) {
				return new ResponseEntity<>(usuario, HttpStatus.OK); // login correcto
			} else {
				return new ResponseEntity<>(HttpStatus.FORBIDDEN); // contraseña incorrecta
			}

		} catch (Exception e) {
			return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@PutMapping("/usuarios/{id}/grupo")
	public ResponseEntity<?> actualizarGrupo(
			@PathVariable String id,
			@RequestBody Map<String, String> body) {

		String nuevoGrupo = body.get("grupoid");

		int result = service.actualizarGrupo(id, nuevoGrupo);

		if (result == 1) {
			return ResponseEntity.ok("Grupo actualizado correctamente");
		} else {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body("Usuario no encontrado");
		}
	}

}
