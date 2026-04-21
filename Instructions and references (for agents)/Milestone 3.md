# Group Milestone 3

## Player Enhancements

In this milestone, your team will implement a sophisticated automated player strategy, and
deploy one of your players to the Azure cloud. You will also write a "player rating" harness - a
program that runs thousands of games between automated players in order to rank them.
The tasks for this milestone are:

1. Player rating harness
2. Automated player improvements
3. Cloud deployment for players
4. Code review

## Timeline

This milestone is expected to be completed within roughly two one-week "sprints". For each
sprint, you will plan work, submit your progress, and retrospect in order to identify ways to
improve in the future.

## Submission (each sprint)

These artifacts should be submitted at the end of each sprint.

1. (Team facilitator) Submit the sprint plan PDF on Moodle
2. (Team facilitator) Create a GitHub release of your repository and submit the zip file from
    your release on Moodle.
       a. Create a new tag for each release, named sprint<#>, replacing <#> with the
          sprint number. This milestone covers sprints 8-10.
3. (Team facilitator) Submit the end of sprint report PDF on Moodle
4. (All team members) Fill out the peer feedback form
When the milestone is complete, the team facilitator should create a GitHub release of your
repository. Create a new tag for the release, named milestone3. The zip file of the release,
along with the URL from story 3, should be submitted on Moodle. This additional submission
step should be completed even if the code is the same as an end-of-sprint submission.


### Grading

Grading for sprints uses the standard sprint grading criteria.
Grading for the milestone will focus on the sophistication of your automated player, the
correctness of the cloud deployment, and how well your team responded to code review
feedback.

### General Advice

The general advice from Milestones 1 and 2 still apply here. Some particularly important points
for this milestone:
Don't underestimate the amount of time needed to adopt new technologies. For this
milestone, you'll be using Azure - likely for the first time. Things will take longer than you
expect. Plan with this in mind!
Be creative in sequencing and parallelizing your work. If you approach this work naively, you
would need to write the ratings harness first, then write the new automated player (using the
ratings harness to test its performance), then deploy that player to Azure. Completing these
tasks serially is likely not be possible in the timeline for the milestone. It's critical to identify
ways to make progress on multiple parts of this in parallel. For example, consider deploying
one of your old players to Azure, and replacing it with your new player when it is ready.
Consider starting on your new automated player before the ratings harness is finished.


## Story 1: Player Rating Harness

In this story, you will implement a new harness, which will compare 2 or more automated
players by simulating many games, and reporting on the results.
The harness must allow the user to choose which automated players to play against each other.
The harness must allow more than 4 players to be selected. You will need to decide how your
harness should match up players and compute ratings when there are more than 4 players. The
list of available automated players can be hardcoded into the harness.
The harness must simulate some number of games, and issue a report on the results. Beyond
this, there are no specific requirements. It is up to your team to determine the exact form factor
for the harness, and which specific statistics are produced. Consider which metrics you would
want to examine in order to decide which player is strongest overall. A portion of the grade is
based on how informative your ratings methodology and reporting is.
For example, a harness that loads 4 players, simulates a single game, and rates the players
based on that result is not very informative - random variations in available cards or deck
shuffles may not produce results that don't reflect that actual quality of the player strategies.
Note that you may only have two automated players implemented at this point. To test your
harness with more than 2 distinct players, one option is to make one or both of your automated
players parameterized. E.g. The "Big Money" player might choose different points in the game
at which to start buying Frameworks to optimize their overall deck strength through the end of
the game.

### Story 1 deliverables

1. A player rating harness as described above


## Story 2: Automated Player improvements

In this story, you will either improve one of your existing automated players, or implement a
new, more sophisticated automated player. A new automated player must be capable of
purchasing and using at least 2 different action cards.
The definition of "more sophisticated" is up to you. Possibilities include:
● Players that incorporate the actions of other players into their strategy (e.g. buy
Monitoring cards only if other players are buying attack cards)
● Strategies that adapt to the starting hands (e.g. drawing 5/2 cryptocoins vs. 3/
cryptocoins on the first two hands)
● Strategies that adapt based on which cards are available in the game.
A good litmus test is whether your new player performs better than your old player (according
to your rating harness). At a minimum, this automated player should win more often than it
loses against a Big Money player. Use your ratings harness to evaluate player performance!

### Story 2 deliverables

1. A new Player, or an improvement to an existing automated player
2. Test coverage for the Player


## Story 3: Cloud Deployment of Player

## Server

In this story, you will package your player server in a Docker container, and deploy it to Azure
as an Azure Container App.

### Story 3 deliverables

1. A Dockerfile which packages your network player code into a Docker image
2. A URL at which your network player is publicly available

### Resources & Tutorials

#### Docker

1. Docker extension for VSCode (optional, but recommended)
2. Spring Boot with Docker
3. Dockerfile reference
To build an image, use a "docker build ..." command. If you are building on a laptop with
Apple Silicon (an M1/2/3 chip), you will need to add "--platform linux/amd64" to your "docker
build ..." command.
To run a container based on the image, use a "docker run ..." command
To test a running image, use curl to send requests to its HTTP endpoints. You can also try
running your Engine with a NetworkPlayer, where the NetworkPlayer tries to connect to the
server running in the Docker container. When testing everything locally, the decision endpoint
address will be "localhost:<port>/decide".
To debug a running container, run this command from your terminal to get a bash prompt
inside the container: docker run --rm -it -p 3000:3000/tcp <your image
name>:latest /bin/bash

#### Azure account setup

Only one team member should do this part

1. Activate your Azure Student Account. Follow the link, click "Start free", and enter your
    Brandeis email address. You should not need to enter any payment information.
2. Navigate to "Subscriptions" in the Azure Portal, and select your subscription.


3. Click on "Access Control (IAM)" on the left, then "+ Add", then "Add role assignment"
    at the top:
4. Click on "Privileged Administrator Roles", then select "Contributor", then "Next" at the
    bottom.
5. Leave "User, group, or service principal" checked, then click "Select members".

##### 6. Add each of your teammates, the instructor, and your group's TA by email.

7. Click "Review + assign" at the bottom.
8. Ask your teammates to try to log into the Azure Portal, to ensure they have access to
    your subscription.

#### Pushing a Docker image to the Azure Container Registry

1. Create an Azure Container Registry
2. Enable an admin user on your registry (see https://stackoverflow.com/a/78834237)
3. Push your built image to the container registry using the "docker push ..." command
    a. If you navigate to your new registry and choose the "push a container" button in
       the main section of the screen, it will display some sample commands and
       instructions.

#### Deploying a Docker image as an Azure Container App

1. Deploy a new Container App based on the image you just pushed
    a. Most options are either self-explanatory or can be left as-is, but here are a few
       tips:
    b. Don't use a "quickstart image" on the "Container" setup step
    c. Enable "Ingress" on the "Ingress" setup step
       i. Set it to "Accept traffic from anywhere"
ii. Check "allow insecure connections"


```
iii. Enter the port your application listens on (probably 8080, unless you've
changed defaults) in "Target port"
```
2. After deploying, click “Go to Resource”, then test it by sending a request to the
    "Application URL" for your app:
3. Test it for real by running your Engine, and using a Network Player pointed at the URL
    for your deployed HTTP server.

#### Updating an Azure Container App

Updating an Azure Container App is easy, but requires you to use explicit docker tags on your
images, rather than reusing the default "latest" tag.
To update:

1. Rebuild your docker container, but add a tag (e.g. ":v1.1.0") to your image name. Use a
    new tag each time you make a change.
2. Push the new image to your container registry
3. Go to the "Application->Containers" menu in your Container App in the Azure Portal.
4. Modify the container to use your newly pushed tag, then click "Save as new revision"


# Code review

During each major milestone, your group will need to schedule a code review with either the
instructor or your team's assigned TA. The output of the code review is a combination of
required and optional changes. Your team must implement the required changes in order to
fully complete the milestone.

## Timing of the code review

The best time for the code review during this milestone is during the second sprint. This allows
time for some changes from the milestone to be landed on the main branch, but also leaves
enough time afterward to implement the required changes.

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