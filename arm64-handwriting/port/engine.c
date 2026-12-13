/* LP64 bridge for the recovered recognition core. */
#include <stdint.h>
#include <stddef.h>
#include <stdatomic.h>
#include <stdlib.h>
#include <string.h>
#include <time.h>
#include <sched.h>
#include "engine.h"

#define SPACE_SIZE 0x400000u
#define RAM_START  0x353014u
#define INPUT      0x360000u
#define OUTPUT     0x363000u
#define LOCAL_TM   0x363100u
#define PROBE_PTR  0x364000u
extern unsigned char hw_space[];
extern int hw_call(unsigned, unsigned, unsigned, unsigned, unsigned);
static atomic_flag lock = ATOMIC_FLAG_INIT;
static int mode, initialized;
static unsigned used;
static uint16_t points[4096];

static void enter(void) {
    while (atomic_flag_test_and_set_explicit(&lock, memory_order_acquire))
        sched_yield();
}
static void leave(void) {
    atomic_flag_clear_explicit(&lock, memory_order_release);
}

static int fits(unsigned offset, unsigned bytes, unsigned first) {
    return offset >= first && offset <= SPACE_SIZE && bytes <= SPACE_SIZE - offset;
}

/* All imports reached by the translated Thumb range. Time is read from the
 * host, and localtime fields are laid out at their original 32-bit offsets. */
int64_t hw_service(unsigned a, unsigned b, unsigned c, unsigned service) {
    if (service == 0) {
        struct timespec now;
        if (!fits(b, 8, RAM_START) || clock_gettime(a, &now) != 0) return -1;
        int32_t pair[] = {(int32_t)now.tv_sec, (int32_t)now.tv_nsec};
        memcpy(hw_space + b, pair, sizeof(pair));
        return 0;
    }
    if (service == 1) {
        int32_t seconds;
        struct tm local;
        if (!fits(a, 4, RAM_START)) return -1;
        memcpy(&seconds, hw_space + a, sizeof(seconds));
        time_t when = seconds;
        if (!localtime_r(&when, &local)) return -1;
        int32_t fields[] = {local.tm_sec, local.tm_min, local.tm_hour, local.tm_mday,
                            local.tm_mon, local.tm_year, local.tm_wday, local.tm_yday, local.tm_isdst};
        memcpy(hw_space + LOCAL_TM, fields, sizeof(fields));
        return LOCAL_TM;
    }
    if (service == 2) {
        /* Both stock callers use this allocation solely as a non-null test. */
        void *volatile probe = malloc(a);
        unsigned result = probe ? PROBE_PTR : 0;
        free(probe);
        return result;
    }
    if (!fits(a, c, RAM_START)) return -1;
    if (service == 3 && fits(b, c, 0)) {
        memmove(hw_space + a, hw_space + b, c);
    } else if (service == 4) {
        memset(hw_space + a, b, c);
    } else {
        return -1;
    }
    return a;
}

static int stock_enabled(void) {
    /* The two cached checkAuth fields in this exact shipping ELF. */
    uint32_t cached[2];
    memcpy(cached, hw_space + 0x353004, sizeof(cached));
    return cached[0] != 0 && cached[1] != 0;
}

void hw_init(int new_mode) {
    enter();
    if (stock_enabled() && (!initialized || mode != new_mode)) {
        if (initialized) hw_call(0, 0, 0, 0, 1);
        int status = hw_call(new_mode ? 0x16da8 : 0x101b48, 0, 0, 0, 0);
        initialized = status >= 0;
        mode = new_mode;
        used = 0;
    }
    leave();
}

void hw_point(int x, int y) {
    enter();
    if (used < 4093) {
        points[used++] = (uint16_t)x;
        points[used++] = (uint16_t)y;
    }
    leave();
}

void hw_reset(void) {
    enter();
    used = 0;
    leave();
}

unsigned hw_candidates(uint16_t result[24], int count) {
    enter();
    unsigned length = 0;
    if (initialized && count > 0 && stock_enabled()) {
        points[used] = points[used + 1] = UINT16_MAX;
        memcpy(hw_space + INPUT, points, 2 * (used + 2));
        memset(hw_space + OUTPUT, 0, 2 * 24);
        unsigned limit = count > 24 ? 24 : (unsigned)count;
        int n = hw_call(INPUT, OUTPUT, limit, mode ? 0x207 : 0x8007, 2);
        if (n > 0 && (unsigned)n <= limit) {
            memcpy(result, hw_space + OUTPUT, 2 * n);
            while (length < (unsigned)n && result[length] != 0) ++length;
        }
    }
    leave();
    return length;
}
