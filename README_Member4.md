# Member 4: TA Resource & Synchronization Manager

## 1. My role
`TAResourceManager` controls which TAs are free, gives each student to one free TA,
and protects the shared data used by several threads.

## 2. Tools used
| Tool | Why |
|---|---|
| `Semaphore availableTAs` (fair) | Counts free TAs. Students wait here when all TAs are busy. |
| `ReentrantLock lock` (mutex) | Protects `freeTAs`, `freeCount`, `helped` and `comingLater`. |
| `TA[] freeTAs` + `freeCount` | Stores which TAs are free. |

The semaphore starts with 0 permits. Each call to `addTA` adds one.

## 3. Methods
| Method | Called by | What it does |
|---|---|---|
| `addTA(ta)` | Simulation (once per TA) | Registers a TA as free |
| `tryAssignTA(s)` | Student | Takes a TA without waiting; returns `false` if it cannot |
| `assignTA(s)` | Student on a chair | Waits until a TA is free |
| `giveStudentToTA(s)` | This class only | Removes a TA from the array and wakes it |
| `releaseTA(ta)` | TA | Makes the TA free again |
| `incHelped()` / `getHelped()` | TA / GUI | Number of helped students |
| `incComingLater()` / `decComingLater()` | Student | Student leaves / comes back |
| `getComingLater()` | GUI | Students who will come later |
| `getFreeCount()` | GUI | Number of free TAs |

## 4. Student flow
1. The student calls `tryAssignTA`. If it returns `true`, a TA helps the student.
2. Otherwise the student tries to take a chair (`ChairManager`, Member 3).
3. With a chair, the student calls `assignTA`, waits, then leaves the chair.
4. With no chair, the student leaves and repeats the same steps later.

## 5. Synchronization
- **No two students get the same TA:** a TA is removed from the array inside the lock,
  and returns only through `releaseTA`.
- **No race conditions on shared data:** it is read and changed only while holding the lock
  (the constructor runs before any thread starts).
- **No deadlock inside this class:** it uses one lock and never waits on a semaphore
  while holding it. `unlock()` is always in `finally`.
- **Order in `releaseTA`:** the TA goes back into the array first, then `release()`.
- **Fairness:** waiting students are served in the order they called `acquire()`.
  `tryAcquire(0, TimeUnit.SECONDS)` respects this order; `tryAcquire()` does not.

## 6. Rules for other members
- Create only one `TAResourceManager` and share it.
- Call `addTA` once for each TA.
- Call `releaseTA` once after each student.
- The TA must clear its current student **before** calling `releaseTA`.

## 7. Testing
The project version of the class was run with these inputs (TAs, chairs, students):
(2,3,20), (1,0,5), (1,3,10), (5,2,3), (3,3,60).
All students were helped, working TAs never exceeded the number of TAs,
and at the end all TAs were sleeping. Passing tests do not prove that no race condition exists.

## 8. Limitations
- The class does not check for wrong use (for example calling `releaseTA` twice).
- A student who has just taken a chair but has not yet called `assignTA`
  is not in the queue yet, so another student could get ahead.
- The most recently freed TA is chosen first, so TAs may not share the work equally.

## 9. How to run the project
```
javac *.java
java Main
```
