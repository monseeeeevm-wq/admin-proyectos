package com.mx.cbtis.controller;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.ModelAndView;

import com.mx.cbtis.modelo.Comentarios;
import com.mx.cbtis.modelo.Proyectos;
import com.mx.cbtis.modelo.Tareas;
import com.mx.cbtis.modelo.Usuario;

@Controller
public class GestorController {
	private static final Logger LOGGER = LoggerFactory.getLogger(GestorController.class);
	private static final String VISTA_PROYECTO = "proyecto";
	private static final String GESTOR_URL = System.getenv().getOrDefault("GESTOR_URL", "http://localhost:8081");
	private static final String URL_ADD_TAREAS = GESTOR_URL + "/addTareas";
	
	
	@GetMapping("/")
	public String getHome() {
		return "home";
	}
	
	@GetMapping("/tutorial")
	public String getTutorial() {
		return "tutorial";
	}
	
	@GetMapping("/manual")
	public String getManual() {
		return "manual";
	}
	
	@GetMapping("/login")
	public String getLogin() {
		return "login";
	}
	
	@GetMapping("/register")
	public String getRegister(Model modelo) {
		
		Usuario usuario = new Usuario();
		modelo.addAttribute("usuario", usuario);
		
		return "register";
	}
	
	@PostMapping("/saveUsuario")
	public ModelAndView setSaveUsuario(@ModelAttribute Usuario usuario) {
                   
    	RestTemplate template = new RestTemplate();
    	String urlservicebd = GESTOR_URL + "/addUsuario";
    	template.postForEntity(urlservicebd,usuario,Integer.class);

    	return new ModelAndView("redirect:/login");

	}
	
	@GetMapping("/inicio")
	public String getInicio(Model modelo) {
		
		Proyectos proyectos = new Proyectos();
		modelo.addAttribute("proyectos", proyectos);
		
		return "inicio";
	}
	
	@PostMapping("/saveProyecto")
	public ModelAndView setSaveProyecto(@ModelAttribute Proyectos proyecto) {
		String error = validarProyecto(proyecto);
		if (error != null) {
			ModelAndView mav = new ModelAndView("inicio");
			mav.addObject("proyectos", new Proyectos());
			mav.addObject("error", error);
			return mav;
		}
		RestTemplate template = new RestTemplate();
		String urlservicebd = GESTOR_URL + "/addProyecto";
		template.postForEntity(urlservicebd, proyecto, Integer.class);
		return new ModelAndView("redirect:/inicio");
	}

	private String validarProyecto(Proyectos p) {
		if (p == null || vacio(p.getNombre()) || vacio(p.getDescripcion())
				|| vacio(p.getFecha_inicio()) || vacio(p.getFecha_finalizacion())) {
			return "Datos incompletos: nombre, descripción y fechas son obligatorios";
		}
		return null;
	}

	private boolean vacio(String s) {
		return s == null || s.trim().isEmpty();
	}

	@PostMapping("/consultarProyectos")
	public ResponseEntity<Object> consultarProyectos(Model modelo) {
		try {
			RestTemplate template = new RestTemplate();
			String urlservicebd = GESTOR_URL + "/buscarProyectos";
			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_JSON);
			Proyectos[] response = template.postForObject(urlservicebd, headers, Proyectos[].class);
			List<Proyectos> proyectos = Arrays.asList(response);
			modelo.addAttribute("listaProyectos", proyectos);
			return new ResponseEntity<Object>(proyectos, HttpStatusCode.valueOf(200));
		} catch (RestClientException e) {
			return new ResponseEntity<Object>("No fue posible consultar los proyectos: " + e.getMessage(),
					HttpStatus.BAD_GATEWAY);
		}
	}

	@PostMapping("/eliminarProyecto")
	public ModelAndView eliminarProyecto(@RequestBody Proyectos proyecto) {
		LOGGER.info("El id del proyecto es: {}", proyecto.getId_proyecto());
		RestTemplate  template = new RestTemplate();
		String urlservicebd = GESTOR_URL + "/deleteProyecto";
		HttpEntity<Proyectos> request = new HttpEntity<Proyectos>(proyecto); 
		template.exchange(urlservicebd, HttpMethod.DELETE,request,Integer.class);
	
		return new ModelAndView("redirect:/inicio");
	}
	
	@PostMapping("/actualizarProyecto")
	public ResponseEntity<Object> updateProyecto(@RequestBody Proyectos proyecto) {
		try {
			RestTemplate template = new RestTemplate();
			Map<String, Integer> params = new HashMap<String, Integer>();
			params.put("id_proyecto", proyecto.getId_proyecto());
			String urlservicebd = GESTOR_URL + "/buscarProyecto?id_proyecto={id_proyecto}";
			Proyectos proyectos = template.getForObject(urlservicebd, Proyectos.class, params);
			return new ResponseEntity<Object>(proyectos, HttpStatusCode.valueOf(200));
		} catch (HttpClientErrorException e) {
			if (e.getStatusCode().value() == 404) {
				return new ResponseEntity<Object>("El proyecto solicitado no existe", HttpStatus.NOT_FOUND);
			}
			return new ResponseEntity<Object>("No fue posible consultar el proyecto: " + e.getMessage(),
					HttpStatus.BAD_GATEWAY);
		} catch (RestClientException e) {
			return new ResponseEntity<Object>("No fue posible consultar el proyecto: " + e.getMessage(),
					HttpStatus.BAD_GATEWAY);
		}
	}

	@PostMapping("/verificarLogin")
	public ResponseEntity<Usuario> verificarUsuario(@RequestBody Usuario paramUser) {
		String urlservicebd = GESTOR_URL + "/getUsuarioLogin";
		RestTemplate template = new RestTemplate();
		ResponseEntity<Usuario> respuesta = template.postForEntity(urlservicebd, paramUser, Usuario.class);
		return ResponseEntity.status(respuesta.getStatusCode()).body(respuesta.getBody());
	}
	
	
	@PostMapping("/consultarUsuarios")
	public ResponseEntity<Object> consultarUsuarios(Model modelo) {
		
		RestTemplate template = new RestTemplate();
		String urlservicebd = GESTOR_URL + "/buscarUsuarios";
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);
		Usuario[]  response = template.postForObject(urlservicebd, headers, Usuario[].class);
		List<Usuario> usuarios = Arrays.asList(response);
		modelo.addAttribute("listaUsuarios", usuarios);
		
		return new ResponseEntity<Object>(usuarios, HttpStatusCode.valueOf(200));
	}
	
	@PostMapping("/obtenerTareas")
		public ResponseEntity<List<Tareas>> obtenerTareas(@RequestBody Tareas idProyecto, Model modelo) {
	    String urlservicebd = GESTOR_URL + "/getTarea";
	    RestTemplate template = new RestTemplate();
	    HttpHeaders headers = new HttpHeaders();
	    headers.setContentType(MediaType.APPLICATION_JSON);
	    Tareas[] response = template.postForObject(urlservicebd, idProyecto, Tareas[].class);
	    List<Tareas> listaTareas = Arrays.asList(response);
	    modelo.addAttribute("tareas", listaTareas);
	    return ResponseEntity.ok(listaTareas);
	}
	
	@PostMapping("/obtenerComentarios")
		public ResponseEntity<List<Comentarios>> obtenerComentarios(@RequestBody Comentarios idComentario, Model modelo) {
	    String urlservicebd = GESTOR_URL + "/getComentario";
	    RestTemplate template = new RestTemplate();
	    HttpHeaders headers = new HttpHeaders();
	    headers.setContentType(MediaType.APPLICATION_JSON);
	    Comentarios[] response = template.postForObject(urlservicebd, idComentario, Comentarios[].class);
	    List<Comentarios> listaComentarios = Arrays.asList(response);
	    modelo.addAttribute("comentarios", listaComentarios);
	    return ResponseEntity.ok(listaComentarios);
	}
	
	//Liliana
	@GetMapping("/proyecto")
	public String getProyecto(Model modelo) {
		Tareas tarea = new Tareas();
		modelo.addAttribute("tarea", tarea);
		
		Comentarios comentario = new Comentarios();
		modelo.addAttribute("comentarios", comentario);
		
		RestTemplate template = new RestTemplate();
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);
		
		String urlservicebdUsuario = GESTOR_URL + "/buscarUsuarios";
		Usuario[] responseUsuario = template.postForObject(urlservicebdUsuario, headers, Usuario[].class);  
		List<Usuario> usuarios = Arrays.asList(responseUsuario);
		modelo.addAttribute("listaUsuarios", usuarios);
		
		return VISTA_PROYECTO;
	}
	
	@GetMapping("/tarea")
	public String getTarea(Model modelo) {

		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);
		Tareas tareas = new Tareas();
		modelo.addAttribute("tareas", tareas);
		
		return VISTA_PROYECTO;
	}
	
	@PostMapping("/saveTarea")
	public ModelAndView setSaveTareas(@ModelAttribute Tareas tareas) {
		
		RestTemplate template = new RestTemplate();
		String urlservicebd = URL_ADD_TAREAS;
		template.postForEntity(urlservicebd, tareas, Integer.class);
		ModelAndView mav = new ModelAndView("redirect:/proyecto");
		mav.addObject("id_proyecto", tareas.getId_proyecto());
		
		return mav;
	}
	@PostMapping("/saveComentario")
	public String setSaveComentario(@RequestBody Comentarios comentarios) {
		
		RestTemplate template = new RestTemplate();
		String urlservicebd = GESTOR_URL + "/addComentario";
		template.postForEntity(urlservicebd, comentarios, Integer.class); 
		
		return VISTA_PROYECTO;
	}
	
	
	@PostMapping("/actualizarTarea")
	public ResponseEntity<Object> updateTarea(@RequestBody  Tareas tarea) {
		RestTemplate template = new RestTemplate();
		Map<String,Integer> params = new HashMap<String,Integer>();
		params.put("id_tarea", tarea.getId_tarea());
		String urlservicebd = GESTOR_URL + "/buscarTarea?id_tarea={id_tarea}";
		Tareas tareas = template.getForObject(urlservicebd, Tareas.class, params);
		
		return new ResponseEntity<Object>(tareas, HttpStatusCode.valueOf(200));
	}
	
	@PostMapping("/eliminarTarea")
	public ModelAndView eliminarTarea(@RequestBody Tareas tareas) {
		LOGGER.info("El id de la tarea es: {}", tareas.getId_tarea());
		RestTemplate template = new RestTemplate();
		String urlservicebd = GESTOR_URL + "/deleteTareas";
		HttpEntity<Tareas> request = new HttpEntity<Tareas>(tareas);
		template.exchange(urlservicebd, HttpMethod.DELETE,request,Integer.class);
		
		
		return new ModelAndView("redirect:/proyecto");
	}
	
	@PostMapping("/verificarTarea")
	public ResponseEntity<Integer> verificarTarea(@RequestBody Tareas paramName){
		String urlservicebd = URL_ADD_TAREAS;
		RestTemplate template = new RestTemplate();
		ResponseEntity<Integer> respuesta = template.postForEntity(urlservicebd, paramName, Integer.class);
		return ResponseEntity.status(respuesta.getStatusCode()).body(respuesta.getBody());
	}
	
	@PostMapping("/cambiosTareas")
	public ResponseEntity<Integer> cambiosTareas(@RequestBody Tareas paramDatos){
		String urlservicebd = URL_ADD_TAREAS;
		RestTemplate template = new RestTemplate();
		ResponseEntity<Integer> respuesta = template.postForEntity(urlservicebd, paramDatos, Integer.class);
		return ResponseEntity.status(respuesta.getStatusCode()).body(respuesta.getBody());
	}
	
	@PostMapping("/consultarTareas")
	public ResponseEntity<Object> consultarTareas() {	
		RestTemplate template = new RestTemplate();
		String urlservicebd = GESTOR_URL + "/buscarTareas";
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);
		Tareas[]  response = template.postForObject(urlservicebd, headers, Tareas[].class);
		List<Tareas> tareas = Arrays.asList(response);
		return new ResponseEntity<Object>(tareas, HttpStatusCode.valueOf(200));

	}
	
	@PostMapping("/consultarComentarios")
	public ResponseEntity<Object> consultarComentarios() {	
		RestTemplate template = new RestTemplate();
		String urlservicebd = GESTOR_URL + "/buscarComentarios";
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);
		Comentarios[]  response = template.postForObject(urlservicebd, headers, Comentarios[].class);
		List<Comentarios> comentarios = Arrays.asList(response);
		return new ResponseEntity<Object>(comentarios, HttpStatusCode.valueOf(200));

	}
}