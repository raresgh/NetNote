|  Key  | Value                                         |  
|  ---  |-----------------------------------------------|  
|  Date :  | 22/01/2025                                    |  
|  Time :  | 14:45-15:15                                   |  
|  Location :  | DW PC1 Cubicle 13                             |  
|  Chair  | Kazuki                                        |  
|  Minute  Taker  | Bogdan                                        |  
|  Attendees :  | Cristian, Rares, Bogdan, Alex , Maks , Kazuki |
|  Absentees: | -                                             | 

Agenda  Items :
-  Opening  by  chair  (1  min )
-  Check - in :  How  is  everyone  doing & how is preparation for the final exams going? Does everybody have enough lines to pass the course? (3  min)
-  Announcements  by  the  TA  (2  min)
-  Approval  of  the  agenda  -  Does  anyone  have  any  additions ?  (1 min)
-  Approval  of  last  minutes  -  Did  everyone  read  the  minutes  from  the  previous  meeting ?  (1  min )

-  Presentation  of  the  current  app  to  TA  (5-7  min)
    * Using the app without a mouse
    * Language switch
    * Tags and references
    * Adding a file to the database (not finished yet)
- Clean up the branches on gitlab and maybe adding javadoc. (5 min)
- Go through all the feedbacks that we got during this project to check whether we missed something. (8 min)
- Go through all the backlog to see whether we cleared all the requirements. (8 min)
- Check whether the app is fully functional. (8 min)
- Talking  Points :  ( Inform /  brainstorm /  decision-making /  discuss )

    - Inform: CODE FREEZE IS THIS SUNDAY!!!!! (1 min)
    - Brainstorm: What is still not done? Can we manage to finish everything before Friday? (5 min)
    - Decision-making: Should we still work on the project? Or can we say that the product is complete/shippable? (4 min)
    - Discuss: If there are tasks still to be done, who should do what and before when? (3 min)
- Summarize  action  points :  Who ,  what ,  when ?  (2  min )
    * Recap assigned issues both Tuesday and Wednesday
- Good luck on the final exams!!!!
- Feedback  round :  What  went well?  (1-2  min )
- Planned  meeting  duration  !=  actual  duration ?  Where / why  did  you  mis - estimate ?  (1  min )
- Question  round :  Does  anyone  have  anything  to  add  before  the  meeting  closes ?  (3  min )
- Closure  (1  min )


## Notes from Week 9


### Announcements by the TA

- None

### Presenting the app to the TA

- Shortcuts work
- Extra languages work
- Interconnected content works
- No more errors in terminal


### Cleaning up GitLab and JavaDoc

- Too many created branches, lets cut the extra fluff
- We should add more javadoc comments to all the classes


### Feedback reviews

- Code contribution was decent, working on more descriptive merge requests.
- Implemented features were terrible because of crashes and errors. Now a large majority have been fixed.
    - Still a bug when you click change collection with no collection selected.
- Issues became more descriptive with better labeling and milestones. We also time tracked most of the issues.
- Fixed technology feedback
    - Custom singleton removed
    - Cleaned up the entry-point of the app, moved complexity to a controller
    - Removed hardcoded strings in server
- Usability and accessibility is mostly okay, a pop-up should have a different text color other than grey which is hard to see.
- It is possible to use the application without a mouse.

- **We still don't have a pop-up to check for server on startup.**

- **We must check on Mattermost if we need to change the identifiers of collections to strings**

- **BUG:** There must always be a character left in the note, **high-priority**.

### What is still not done

Recommended to finish before friday!

- Bogdan:
    - Separate services and controllers in the backend
    - MAYBE switch the unique identifier for collections to strings instead of id
    - Add app start pop-up if server is not detected

### Do we still add more to the project


No. Except for Bogdan's tasks, other features are frozen.


Good luck in exams!


Total time: 30 minutes