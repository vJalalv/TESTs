import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

public class TAResourceManager {

    private Semaphore availableTAs = new Semaphore(0, true);
    private TA[] freeTAs;
    private int freeCount = 0;
    private int helped = 0;
    private int comingLater = 0;
    private ReentrantLock lock = new ReentrantLock();

    public TAResourceManager(int numOfTAs) {
        freeTAs = new TA[numOfTAs];
    }

    public void addTA(TA ta) {
        releaseTA(ta);
    }

    public boolean tryAssignTA(Student s) throws InterruptedException {
        if (!availableTAs.tryAcquire(0, TimeUnit.SECONDS)) {
            return false;
        }
        giveStudentToTA(s);
        return true;
    }

    public void assignTA(Student s) throws InterruptedException {
        availableTAs.acquire();
        giveStudentToTA(s);
    }

    private void giveStudentToTA(Student s) {
        TA ta;
        lock.lock();
        try {
            freeCount--;
            ta = freeTAs[freeCount];
        } finally {
            lock.unlock();
        }
        ta.assignStudent(s);
    }

    public void releaseTA(TA ta) {
        lock.lock();
        try {
            freeTAs[freeCount] = ta;
            freeCount++;
        } finally {
            lock.unlock();
        }
        availableTAs.release();
    }

    public int getFreeCount() {
        lock.lock();
        try {
            return freeCount;
        } finally {
            lock.unlock();
        }
    }

    public void incHelped() {
        lock.lock();
        try {
            helped++;
        } finally {
            lock.unlock();
        }
    }

    public int getHelped() {
        lock.lock();
        try {
            return helped;
        } finally {
            lock.unlock();
        }
    }

    public void incComingLater() {
        lock.lock();
        try {
            comingLater++;
        } finally {
            lock.unlock();
        }
    }

    public void decComingLater() {
        lock.lock();
        try {
            comingLater--;
        } finally {
            lock.unlock();
        }
    }

    public int getComingLater() {
        lock.lock();
        try {
            return comingLater;
        } finally {
            lock.unlock();
        }
    }

}
