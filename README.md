# Progetto T-WEB
> Live service: https://silent-hermit-berta-forge-d38249a2.koyeb.app

### Table of contents
- [Description](#description)
- [Targets](#targets)
- [Stack](#stack)
- [Tools](#tools)
- [Implementation](#implementation)


## Description
The project follows one of the preset aspects:
> Choosen one in **Bold**
- Ecologia e rapporto con la natura pratiche sostenibili
- **Supporto alla creatività e alle arti**
- Tessitura di comunità civica e planetaria
- Benessere psicologico e fisico
- Occupazione e organizzazione familiare
- Lotta alla violenza e risoluzione di conflitti
- **Apprendimento continuativo, conoscenza e cultura**

The project is named "Idea shop"
A web application that let's you get ideas and avoid scope creep for your own projects(Games, Website, Applications), a dev made product for devs.

The website let's you create project where, using a virtual currency, you can buy ideas from an automatically generated shop that updates every time you buy or every hour.

Once you implement the idea you tick it off and get some currency back to buy more cards with ideas, also you can buy an extended version of the card for extra currency giving you code snippets and assets.

## Targets
The target for this application are all Solo Developers or small teams, the age group could be whatever but this is supposed to be a fun and game like way to limit your scope and to give yourself a challenge while developing, so teens and young adults are the main focus still.

## Stack
The stack required for the project is the JSRS
- Java
- Spring
- React(Typescript)
- Supabase(Based on postgress)

## Tools
External tools and APIs used in the project
- [Github](https://github.com), Possibility to load your projects directly from github and login with it.
- [Google](https://google.com), Login with google

## Implementation
Following informations are the target of developers that are interested in the architecture of this service

### Response format
The responses are sent as JSON and follow this pattern
```json
{
  "Data": {
    "Messagge": "In case of errror you would find details here"
  },
  "Status": "Error | Success"
}
```

### Endpoints

| Section  | endpoint     | method | Data                                        |
|----------|--------------|--------|---------------------------------------------|
| /Users   | /            | get    | returns a list of all users                 |
| /Users   | /new         | put    | creates a new user                          |
| /Users   | /{id}        | get    | returns the informations of a specific user |
| /Users   | /{id}/delete | delete | delete a user                               |
| /Users   | /{id}/update | post   | updates the informations of a user          |


> Old readme, remember to update