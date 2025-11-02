# Zelfreflectie 1
## Pre coaching

### Geschatte Progress (in procent): 27%

### Status

Aan het begin verliep het werk wat langzaam vanwege de vele voorbereidende taken en het beperkte aantal infosessies. Inmiddels, nu de basis (“foundation”) is gelegd, verloopt de ontwikkeling veel sneller.

We zijn nog niet lang bezig met de daadwerkelijke user stories. In de eerste anderhalve week lag de focus vooral op het opzetten van het project en het domeinmodel. Tim werkte voornamelijk aan de Restaurant Service en het domein van Delivery Service, terwijl Nichola zich richtte op het grotere Order Service-project.

Gelukkig zijn we inmiddels overgeschakeld naar het werken aan user stories en hebben we al een aantal redelijk afgerond (voor zover mogelijk).

### Stories

- **US24:**  
  
  _Als KDG wil ik bestellingen automatisch laten weigeren na vijf minuten zonder beslissing._

  **Vraag:**  
  
  Vindt u de keuze om hier met `@Scheduled` te werken goed, of wilt u liever dat we gebruik maken van bijvoorbeeld events?


- **US8:**
  
  _Als eigenaar wil ik wijzigingen kunnen inplannen zodat ze samen op een gekozen tijdstip live gaan._

  **Vraag:**

  Ik heb het `PublicationSchedule`-object geïmplementeerd als aparte aggregate root. Dit leek me volgens DDD de juiste keuze, zodat het een eigen lifecycle heeft en in een iets andere context geplaatst kan worden. De implementatie is nog niet volledig; zou u willen beoordelen of dit de juiste aanpak is?

### Quality

Kwaliteit is iets waar wij ons enorm hard op focussen. Daarom proberen we van het begin dingen al zo goed mogelijk uit te werken volgens de SOLID principes. Omdat we nog moeten zien hoe dat we communicatie tussen verschillende services moeten implementeren staan de issues die "voorlopig" klaar zijn op **review** op GitLab. 

We hebben ook gekozen voor een pipeline met een build & test stage te testen bij de order service. Dit zorgt ervoor dat het niet meer mogelijk is om code die niet build, of met falende tests naar de main branch te mergen. In de toekomst willen we dit ook aan de andere services toevoegen.


### Vragen

- Is het de bedoeling dat we zelf issues toevoegen op GitLab buiten de user stories die we gekregen hebben?
- Zit de package structuur in de projecten goed?
- Volgens wat ik vind mag je in een application service repositories van meerdere aggregates gebruiken, maar ik wil het graag nog is navragen. Is dit correct?

## Post coaching
### Feedback

We moesten erop letten dat de weights van de user stories goed in balans bleven tussen ons beiden. Dit hebben we opgelost door van tevoren issues te claimen en zorgvuldig te letten op de weights, zodat er een mooie verdeling ontstond.

# Zelfreflectie 2
## Pre coaching

### Geschatte Progress (in procent): 90%

### Status

We zijn bijna klaar met de implementatie van alle user stories. Omdat sommige issues enorm vroeg in het project gemaakt zijn, hebben we ervoor gekozen om de issues die klaar zijn op review te zetten.

Na het laatste evaluatiemoment zullen we de user stories die op review staan nakijken en afronden.

### Stories

### Quality

We zijn enorm tevreden over de kwaliteit van ons project, ook al zijn er nog wel veel details die we moeten opschonen en afwerken.

### Vragen

- Ik heb zoals u gevraagd heeft de messaging event listeners verplaatst naar de infrastructure laag. Verder heb ik ook geprobeerd om de gerelateerde events te laten lopen via 1 queue. Dit was echter echt een nachtmerrie. Ik heb hiervoor een eigen converter opgezet en ook met reflectie gewerkt waardoor de code dus erg begint te lijken op een soort framework, maar ik vond echt geen andere manier. Zou u dit even kunnen nakijken en mogelijk zeggen als er een betere manier is want ik ben echt tegen een muur aangelopen. De gerelateerde klassen zijn:
  - `infrastructure.messaging.EventTypeBasedMessageConverter`
  - `infrastructure.messaging.RabbitMQOrderEventListener`
  - `domain.DomainEvent`

Even ter extra uitleg: het probleem was dat conversie via \_\_TypeId\_\_ in RabbitMQ niet werkte waardoor de message in een random methode kwamen. De custom converter samen met de DomainEvent class vertaald messages via de eventType property naar de juiste class. Dit kan dan gebruikt worden voor routing naar de juiste methode.

Ik vond dit het gemakkelijkste om verder uit te breiden en te onderhouden naar de toekomst toe.

## Post coaching
### Feedback

- Er mag geen stripe payment logica in de application layer zitten. Dit moet in de infrastructure laag gebeuren.
- In restaurant service wordt vanuit de application layer de RabbitMQPublisher direct aangesproken. Dit moet via een interface.
- Max dishes per restaurant logica zit voor scheduling in de application layer. Dit moet naar het domein verplaatst worden.

# Zelfreflectie 3 (02/10/2025)
## Pre coaching

### Geschatte Progress (in procent): 100%

### Status

We hebben het project afgerond en alle user stories geïmplementeerd. Na het laatste evaluatiemoment hebben we de user stories die op review stonden nagekeken en afgerond. Ook hebben we de feedback van de vorige sessie verwerkt in onze code.

### Quality

We zijn nog steeds erg tevreden over de kwaliteit van ons project. We hebben de code opgeschoond en geoptimaliseerd waar nodig.

Alhoewel onze codebase overheen de 3 services redelijk consistent is zijn er hier en daar dingen geimplementeerd op verschillende manieren of zijn mogelijk bepaalde design patterns overbodig (state pattern in delivery service). We hebben echter besloten dit in sommige gevallen te laten voor wat het is omdat het leerzaam was verschillende benaderingen te verkennen. Het laat bovendien ons verhaal ook zien. Het belangrijkste is dat we kritisch kunnen kijken naar technieken, keuzes kunnen verantwoorden en uit dit project kunnen leren.