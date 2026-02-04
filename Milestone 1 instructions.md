# Group Milestone 1

## ATG v1.

In this milestone, your team will rewrite or refactor your Automation: The Game prototype to
add more functionality, and use the interfaces in the provided ATG API. You will also implement
two different game players: a human player which takes input from the console, and an
automated player that follows a well-defined purchasing strategy. See "Resources" below for
links to the API.
The five tasks for this milestone are:

1. Game engine implementation
2. Game harness implementation
3. Console player implementation
4. "Big Money" automated player implementation
5. Code review

## Timeline

This milestone is expected to be completed within roughly three one-week "sprints". For each
sprint, you will plan work, submit your progress, and retrospect in order to identify ways to
improve in the future.

## Submission

These artifacts should be submitted at the end of each sprint.

1. (Team facilitator) Submit the sprint plan PDF on Moodle
2. (Team facilitator) Create a GitHub release of your repository and submit the zip file from
    your release on Moodle.
       a. Create a new tag for each release, named sprint<#>, replacing <#> with the
          sprint number.
3. (Team facilitator) Submit the end of sprint report PDF on Moodle
4. (All team members) Fill out the peer feedback form
When the milestone is complete, the team facilitator should create a GitHub release of your
repository. Create a new tag for the release, named milestone1. The zip file of the release
should be submitted on Moodle. This additional submission step should be completed even if
the code is the same as an end-of-sprint submission.


### Grading

Grading for sprints uses the standard sprint grading criteria.
Grading for the milestone will focus on how well your engine implements the rules of the
game, how usable the console player and harness are, whether your engine, players, and
harness are bug-free, and how well your team responded to code review feedback.

### General Advice

Plan your sprints wisely. Leave plenty of time for merging, code reviews, testing, and bug
fixing. If you plan to fully complete all 4 stories right before the end of the 3rd sprint, you will
have no time to test or get feedback, and will likely need to use a 4th sprint to finish the
milestone, which in turn will crunch the schedule for later milestones. You will also likely receive
lower individual sprint scores due to lack of work being merged to main each sprint.
Think about how to parallelize work. For example, if you plan to fully complete one major story
per week, without working on the others at all, you won't have enough work to keep everyone
busy each week, and your last feature will end up squeezed for time when your first features
take longer than expected.
Don't over-design up front. When you first start to code on a larger project, it is easy to get
paralyzed by the need to fully design the system before starting. Don't let this paralyzation
happen - some initial design is useful, but when you start to go around in circles, the best thing
to do is to start coding to learn more about the problem.
Don't under-design up front. Conversely, if your team doesn't discuss an initial approach at all,
multiple people will end up duplicating work or working in incompatible ways. Talk about, and
try to agree on some high level components, without slipping into over-designing.
Communicate often. Your initial plans, ideas, and designs will change as you get into the
project. Communicate roadblocks, changes, or new ideas to your team as soon as possible so
that the team can work in a coordinated fashion.
Test and refactor early and often. Practice Test Driven Development, or, failing this, write a
small amount of code and test it before moving on. When your code isn't easily testable,
refactor it to modularize. Don't be afraid to introduce helper classes or functions. The more you
encapsulate common or complicated functionality in well tested classes or functions, the easier
the later projects in this class will be.
Work in small increments. You are used to completing entire projects at once, submitting them,
and moving on to the next project. This is a bad habit that you should break - identify small


changes or additions, complete them (and test them), then commit and merge those changes
to main, or at least to a branch. Working on huge changes for a long time, and then merging
them all at once is disruptive to the rest of your team, and will cause hard-to-find bugs that
slow you all down.
Use code generation tools productively. The amount of work in this milestone is designed with
the expectation that you will use code generation tools to assist with the implementation and
testing. However, the body of work here is likely too large and complex to wholesale delegate
to a coding agent. Additionally, part of the required challenge of the assignment is figuring out
how to split up and parallelize work across multiple team members. Experiment with code
generation tools to find the most effective and efficient ways to leverage them, but don't
expect to be successful if you attempt to completely outsource the project to them.

### Resources

#### ● ATG API

○ You want version 1.5.x (the most recent 1.5 version, e.g. 1.5.2 as of this writing)
■ Don't use the 2.x versions!
○ Package on Maven Central
○ Javadocs
● You are free to use any language features or Java standard libraries for all assignments.
● You are free to use any third party libraries available via the Maven Central Repository
● You are free to use code generation tools (CoPilot, ChatGPT, Gemini, etc) for all
assignments.
● You can play the full Dominion game free online here: https://dominion.games/
(registration required)

## Story 1: Game Engine

In this story, you will implement an Engine.

### Story 1 deliverables

1. Classes that implement the Engine interface, and support all cards in the 1.5.x API
2. Unit test coverage for the Engine class and any other utility classes created to support
    the Engine.
    


## Story 2: Console Player

In this story, you will implement a Player that is controlled by a human using the console. Note
that usability is graded. Think about the information that needs to be made available to a
human making decisions during the game, and consider ways to streamline their play
experience.

### Story 2 deliverables

1. An implementation of Player which prompts for input on the console when necessary
2. Unit test coverage of the console player class



## Story 3: Big Money Player

In this story, you will implement a Player that follows a well-defined strategy. Choose from one
of the strategies below (basic, advanced 1, advanced 2), or a combination of the three.

### "Big Money" Player Basic Strategy

A "big money" player will always buy a Framework card if possible; otherwise, it will buy the
highest valued money card that it can afford.

### (Optional) Advanced Strategy 1: Boost Hand

### Expected Value

A "big money" player can follow a more sophisticated strategy: Frameworks are only
purchased if the current hand can afford it, AND if the expected money value of a hand from
the player's deck is close to or greater than the cost of a Framework.
The end result of following this strategy is that more money will be purchased initially, which
will allow the player's deck to maintain purchasing power even after it is diluted by Framework
purchases.

### (Optional) Advanced Strategy 2: Don't end the

### game if losing

A "big money" player can keep track of the number of victory points purchased by itself and its
opponent(s), and avoid purchasing the last Framework (and instead purchase a Module or
Method) if they are not winning.

### Story 3 deliverables

1. An implementation of Player which follows at least the "basic" strategy above
    a. The advanced strategies are completely optional.
2. Unit test coverage of the big money player class



## Story 4: Game Harness

In this story, you will implement a console-based harness that creates some players and
executes a game.

### Story 4 deliverables

1. A "main" class which executes a game of Automation: The Game
2. The exact form factor of the harness is up to you, but it must:
    a. Get user input from the console when needed
    b. Print game events to the console
    c. Report the results of the game to the console
    d. Support running a game with all automated players, all human players, or a mix
3. At least one test of your harness

### Story 4 Advice

For the integration test, keep in mind that your Engine is unit tested already. The harness test
does not need to validate gameplay - it needs to validate that the harness correctly sets up and
uses Players and Engines, and correctly reports game events and results. Think about the
testing strategies we've discussed in class - how can you make this type of testing simpler than
testing your entire codebase?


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