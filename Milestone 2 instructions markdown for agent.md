## Cosi 103a Spring '

# Group Milestone 2

## ATG v2.

In this milestone, your team will extend the first version of Automation: The Game to include
more action cards, introduce a "network player", and implement a new automated player.
The tasks for this milestone are:

1. Updates to support API v
2. "Network Player" implementation
3. Implement another automated player
4. Code review

## Timeline

This milestone is expected to be completed within roughly four one-week "sprints". For each
sprint, you will plan work, submit your progress, and retrospect in order to identify ways to
improve in the future.

## Submission (each sprint)

These artifacts should be submitted at the end of each sprint.

1. (Team facilitator) Submit the sprint plan PDF on Moodle
2. (Team facilitator) Create a GitHub release of your repository and submit the zip file from
    your release on Moodle.
       a. Create a new tag for each release, named sprint<#>, replacing <#> with the
          sprint number. This milestone covers sprints 5-7.
3. (Team facilitator) Submit the end of sprint report PDF on Moodle
4. (All team members) Fill out the peer feedback form
When the milestone is complete, the team facilitator should create a GitHub release of your
repository. Create a new tag for the release, named milestone2. The zip file of the release,
along with the JAR from story 3, should be submitted on Moodle. This additional submission
step should be completed even if the code is the same as an end-of-sprint submission.


### Grading

Grading for sprints uses the standard sprint grading criteria.
Grading for the milestone will focus on how well your engine implements the v2 API, your unit
test coverage of action cards, the implementation of your network player, how sophisticated
your new automated player is, and how well your team responded to code review feedback.

### General Advice

The general advice from Milestone 1 still applies here. In addition:
Carefully sequence your work. This is a coding-heavy milestone - the API updates, new action
cards, network player, and new automated player are each potentially substantial projects on
their own. Think carefully about how to split up and sequence your work - this will be critical in
order to make effective use of your time, avoid unnecessary merge conflicts, and finish the
milestone on schedule.
Consider refactoring your Engine. In an unfactored codebase, an AI coding agent will happily
generate overly complex, buggy code to support the new action cards, then go in circles trying
to test and debug it. If you can factor your action card handling into a set of methods that
mutate a state object and don't depend directly on an engine or full game setup, they will be
much more independent, testable, and AI-modifiable than a less modular design. The
Command design pattern is also a good fit for this problem. Regardless of the specific design,
if the action cards follow good class design principles (cohesion, separation of concerns, loose
coupling), then adding support for the new cards will be a task that an AI agent can complete
more reliably.
Any serious refactoring should be a standalone change, with no behavior change. If you
decide to undertake a refactoring, do it before trying to change behavior. Don't refactor and
change functionality at the same time - the refactor should be committed, pushed, and merged
as a standalone change. Additionally, you should prioritize landing any big refactoring on the
main branch early in the milestone - leaving it until later increases the chance and severity of
nasty merge conflicts.
Don't underestimate the amount of time needed to adopt new technologies. For this
milestone, you'll be writing a HTTP webserver and using Spring - likely for the first time. Things
will take longer than you expect, even if you rely on an LLM to generate and test the code. Plan
with this in mind!


## Story 1: API v2 Support

In this story, you will update your engine and harness to use v2.5.3 of the atg-api, which
includes more action cards, as well as Observers and Events.
See the Card.Type documentation for the complete list of cards that must be supported. Be
sure to read the detailed descriptions of each card (in the "Enum Constant Details" section) for
implementation details.
Think carefully about how to unit test the action card logic - we will be specifically looking for
test coverage that targets the Engine's handling of each action card.
If javadoc.io is down, use this backup site for the javadocs

### Story 1 deliverables

1. Engine, harness, and player code updated to use v2 of the API
2. Unit test coverage for each Action card


## Story 2: Network Player

In this story, you will create the client and server for a network-based player.
The "player client" will implement the Player interface from the ATG API, and be used directly
by the Engine. It will not contain any decision-making logic, and instead will request decisions
from a remote HTTP server - the "player server". The player server will contain all the necessary
decision-making logic, and respond with the chosen decision. The player client itself should not
contain any player logic, and should be able to work with any player server which follows the
server API specifications (found below).
The "player server" will be an HTTP server. It will use an "RPC" (remote procedure call) API
style. It will accept POST requests with JSON bodies that represent the game state and
possible decisions, and respond with a chosen decision.

### Specifications

#### HTTP Server

The player server should expose two HTTP endpoints:
● /decide (POST)
○ Expects a JSON body formatted according to the "DecisionRequest" schema
below
○ Successful (200) responses should include a JSON body formatted according to
the "DecisionResponse" schema below.
○ Unsuccessful responses should use appropriate 4xx or 5xx HTTP response
codes.
● /log-event (POST)
○ Expects a JSON body formatted according to the "LogEventRequest" schema
below
○ Successful (200) responses should have empty bodies.
○ Unsuccessful responses should use appropriate 4xx or 5xx HTTP response
codes.

#### Request / Response formats

The formats below are specified using the JSON Schema format. (Be sure to read up on the
basics of JSON Schema so you can understand the expected structure!)

##### DecisionRequest

###### {


"title": "DecisionRequest",
"description": "An object representing a request for a player to
choose a decision",
"type": "object"
"properties": {
"state": {
"description": "A serialized GameState object"
"type": "GameState"
},
"options": {
"description": "The list of possible Decisions"
"type": "array"
"items": {
"description": "A serialized Decision object"
"type": "Decision"
},
"reason": {
"description": "A serialized Event object"
"type": "Event"
},
"player_uuid": {
"description": "A unique identifier for the player making the
request"
"type": "string"
}
}

##### DecisionResponse

###### {

"title": "DecisionResponse",
"description": "An object representing a decision chosen by the
player",
"type": "object"
"properties": {
"decision": {
"description": "A serialized Decision object"
"type": "Decision"
}
}
}

##### LogEventRequest

###### {

"title": "LogEventRequest",


"description": "An object representing a game event that can be
logged",
"type": "object"
"properties": {
"state": {
"description": "A serialized GameState object"
"type": "GameState"
},
"event": {
"description": "A serialized Event object"
"type": "Event"
},
"player_uuid": {
"description": "A unique identifier for the player this event
is being sent to"
"type": "string"
}
}
}
In the schema above, several objects have "types" that correspond with types provided by the
ATG API. These types are already configured to serialize themselves to JSON in the
appropriate schemas, and so the details of those schemas are not included here.

### Resources & Recommendations

#### Server language

Your HTTP server can be written in any language - this is one of the benefits of modularization
at the system level. However, it is highly recommended to implement it in Java, so you can use
your existing player implementations to make decisions, rather than needing to implement a
new player from scratch. In Java, you also benefit from using all of the classes provided by the
ATG API. But, if you'd prefer to try another language, you are free to do so.

#### Java Server Framework

There are many ways to build an HTTP server in Java. The recommended approach for this
project is to use Spring. Spring is a very heavyweight, opinionated Java framework that makes
it possible to implement a good, compliant webserver with very little code. The price of this,
though, is that the Spring framework itself is large and complex. You only need to learn a tiny
slice of it in order to get a webserver working, but identifying which tiny slice is a challenge.


#### Reference Repository

Here is a sample repo which contains a multi-module Maven project, with a Spring sub-module,
and an example of installing the Guava module needed to support parsing/serializing Guava
objects to JSON: https://github.com/brandeis-cosi-103a/spring-server-example. This is a very
close match to what you'll need to do to get a Spring server running!

#### Other resources

● How to write a RESTful service with Spring
○ Following this guide will get you an HTTP server that accepts GET requests and
responds with JSON
● JSON parsing and Jackson
○ Jackson is the library which handles JSON serialization and parsing
○ This is what will be used to turn classes into JSON when making network
requests, and to parse JSON back into classes when receiving a network request
○ If Jackson is on the classpath, Spring will use it automatically
○ The JSON serialization and parsing will almost seem like magic if you set things
up correctly - if you find yourself doing any manual JSON parsing in the server,
you are probably not on the right track.
○ Jackson tutorial (a general resource on Jackson)
● Guava
○ The ATG API uses Guava's immutable containers (e.g. ImmutableList), which
Jackson can't handle by default. So, we need to customize the Jackson module
by installing a Guava module in our Spring application.
○ Spring Boot: Customizing the Jackson ObjectMapper
○ Guava Spring module
○ StackOverflow relevant thread
○ Source code for JacksonAutoConfiguration
■ You don't need to look deeply at this file, but it is included so you can
see that, even though the configuration seems to work "magically", that
it is actually implemented through a sophisticated, well-encapsulated
class.
● Spring Boot in Visual Studio Code
○ This VSCode extension can make it easier to create a Spring application in your
project

### Story 2 deliverables

1. Code for a player client: An implementation of the Player interface which makes
    decisions by making a network call to a remote server
2. Code for a player server: An HTTP webserver which can respond to the requests made
    by the player client.


## Story 3: New Automated Player

In this story, you will implement a new automated player that takes advantage of the action
cards in the game.
There are many possible strategies to pursue. The minimum requirement for this player is that it
is capable of purchasing and using at least 2 different action cards. In this milestone, the
performance of your player is not measured.

### Story 3 deliverables

1. A new automated player which uses at least 2 different action cards
2. Unit tests for the new player

### Resources

Beginner Dominion strategy guide in 6 parts
Dominion strategies wiki
Five fundamental Dominion deck types


# Code review

During each major milestone, your group will need to schedule a code review with either the
instructor or your team's assigned TA. The output of the code review is a combination of
required and optional changes. Your team must implement the required changes in order to
fully complete the milestone.

## Timing of the code review

The best time for a code review is during the second sprint of a milestone, or early in the third
sprint. This allows time for some changes from the milestone to be landed on the main branch,
but also leaves enough time afterward to implement the required changes.

## Preparation for the code review

Create a branch named code-review-milestone-<#> (replacing <#> with the number of
the milestone) from the git tag that marked the release from your previous milestone.
Open a pull request from the tip of your main branch into this new branch. The description of
the pull request should include a high level summary of the changes to be reviewed, and any
other information that will help the reviewer navigate the changes.
Assign the course staff member who will be reviewing your code and the instructor as the
"Reviewers" on the pull request. The code reviewer will leave their feedback on this pull
request.

## Code review process

Code reviews are performed synchronously - the reviewer and the team should be together (in
person if at all possible, virtually if not) for the review. The entire team is strongly encouraged
to attend; however, if schedule conflicts preclude this, a time should be chosen when at least 2
team members can attend.
The reviewer will "drive" (navigate the code on their laptop). The code review is intended to be
collaborative and interactive - discussion between the reviewer and team is encouraged. The
code reviewer will leave comments on the pull request during the review to summarize
discussions and document suggestions.
Required changes will be explicitly labeled as such - any comment on a code review that is not
clearly specified as required is optional. The code reviewer may take a short amount of time


after the review to mark the set of required changes, and will notify the team when the
feedback is ready to be acted upon.