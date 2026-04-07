package com.pina.poc_calendar.controller;

import com.google.api.client.auth.oauth2.Credential;
import com.google.api.client.extensions.java6.auth.oauth2.AuthorizationCodeInstalledApp;
import com.google.api.client.extensions.jetty.auth.oauth2.LocalServerReceiver;
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow;
import com.google.api.client.googleapis.auth.oauth2.GoogleClientSecrets;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.client.util.DateTime;
import com.google.api.services.calendar.Calendar;
import com.google.api.services.calendar.CalendarScopes;
import com.google.api.services.calendar.model.Event;
import com.google.api.services.calendar.model.EventDateTime;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.InputStreamReader;
import java.util.Collections;

@RestController
public class CalendarPocController {

    private Calendar getCalendarService() throws Exception {
        GoogleClientSecrets clientSecrets = GoogleClientSecrets.load(
                GsonFactory.getDefaultInstance(),
                new InputStreamReader(CalendarPocController.class.getResourceAsStream("/credentials.json"))
        );

        GoogleAuthorizationCodeFlow flow = new GoogleAuthorizationCodeFlow.Builder(
                GoogleNetHttpTransport.newTrustedTransport(), GsonFactory.getDefaultInstance(),
                clientSecrets, Collections.singletonList(CalendarScopes.CALENDAR))
                .setDataStoreFactory(new com.google.api.client.util.store.FileDataStoreFactory(new java.io.File("tokens")))
                .setAccessType("offline")
                .build();

        Credential credential = new AuthorizationCodeInstalledApp(flow, new LocalServerReceiver()).authorize("user");

        return new Calendar.Builder(GoogleNetHttpTransport.newTrustedTransport(), GsonFactory.getDefaultInstance(), credential)
                .setApplicationName("POC Pi.Na")
                .build();
    }

    @PostMapping("/poc/criar-calendario")
    public String criarCalendario(@RequestParam String nomeEmpresa) throws Exception {
        Calendar service = getCalendarService();

        com.google.api.services.calendar.model.Calendar calendario = new com.google.api.services.calendar.model.Calendar();
        calendario.setSummary("Pi.Na - " + nomeEmpresa);
        calendario.setTimeZone("America/Sao_Paulo");

        com.google.api.services.calendar.model.Calendar criado = service.calendars().insert(calendario).execute();

        return "Calendário criado com sucesso! O ID retornado foi: " + criado.getId();
    }

    @PostMapping("/poc/criar-tarefa-agenda")
    public String criarEvento(@RequestParam String calendarId) throws Exception {
        Calendar service = getCalendarService();

        Event event = new Event()
                .setSummary("Desenvolvimento do CRUD de Usuário")
                .setDescription("Tarefa originada do sistema de gerenciamento de tarefas da SPTech.");

        DateTime startDateTime = new DateTime("2026-04-07T17:00:00-03:00");
        event.setStart(new EventDateTime().setDateTime(startDateTime).setTimeZone("America/Sao_Paulo"));

        DateTime endDateTime = new DateTime("2026-04-07T18:00:00-03:00");
        event.setEnd(new EventDateTime().setDateTime(endDateTime).setTimeZone("America/Sao_Paulo"));

        event = service.events().insert(calendarId, event).execute();

        return "POC concluída! Evento criado no calendário da empresa: " + event.getHtmlLink();
    }
}