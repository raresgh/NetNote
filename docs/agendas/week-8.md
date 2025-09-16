# Week 8

| ***Key***        | ***Value***                                                  |  
|------------------|--------------------------------------------------------------|  
| **Date**         | 15-01-2025                                                   |  
| **Time**         | 14:45                                                        |  
| **Location**     | Drebbelweg Cubicle 13                                        |  
| **Chair**        | Maksim                                                       |  
| **Minute Taker** | Cristian                                                     |  
| **Attendees**    | Kazuki, Alex, Cristian,<br/> Maksim , Bogdan (online), Rares |  

## Agenda Items:
- *Opening* (<1 min)
- *Announcements by the TA* (<1 min)
- *Presentation of the current app to TA* (2 min)
    - showcase of: select all collections, edit the list of collections
		- empty title shouldnt close window
		- add toasts (notifications in the corner that disappear)
		- app works pretty well but extra features other than collections not added yet

- *Discussion of the features of the app* (13 min)
    - What bonus features we've implemented already (3 min)
		- language switch almost ready to go (1 bug to fix)
    - Issues in development (3 min)
		- multi collections still needs a couple fixes(?)
    - Features, that we'd want to be implemented in the future (3 min)
		- currently working on all extra features
    
- *Discussion about Tech Feedback* (4 min)
    - What we've managed to fix (2 min)
		- manual json parsing fixed
		- most other fixed handled by Bogdan (main controller, config service, singletons)
		- NoteService created by Rares to do both NoteManager and NoteRepository 
    - Is there anything we still need to fix? (2 min)
		- need to restructure into services etc.
	

- *Discussion about Usability Feedback* (14 min)
	- plan to do usability last week past Wednesday (extra features complicate things)
	- button outlines
	- need styling, contrast etc.
  - Keyboard shortcuts (2 min)
  - Multi-modal visualization (2 min)
	- things with color, symbol, a lot of things to identify
  - Keyboard navigation (2 min)
  	- Kazuki doing arrow keys
  	- add function to escape Key
	- tab locks user into the editor
	- tab not going into side menu
  - Supporting Undo Actions (2 min)
	- currently no support and its very difficult (so we skip it)
  - Error Messages (2 min)
	- should have enough of them already
	- need actual pop-up when no server running (not just console print)
	- let user start client with no local server
  - Informative Feedback (2 min)
	- use toasts
	- should have enough already
  - Confirmation for Key Actions (2 min)
	- need more
	- confirmation on remove collection
	
	!!! Excellent score on feature means:
	- can show client, and they would actually use it
	- add things that might not be in the backlog
	- actually nice to use for user, not just ticking boxes from the backlog
	- "mature, refined" 
	
	! Action points:
	- Rares, Alexandru on embedded files
	- Kazuki on language switch - check manually instantiated strings
	- Bogdan on interconnected content
	- Cristian on change synchronization
	- Maksim on testing
	- Deadline generally sunday


- *Next chair and minute taker* (<1 min)
- *Question round*: Does anyone have anything to add before the meeting closes? (3 min)
- *Closure* (1 min)
- *Total Duration* About 40 min

---

### Chair and Minute Taker for Next Week
- *Chair*: Kazuki
- *Minute Taker*: Bogdan

