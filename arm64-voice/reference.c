/* Android ARM32 reference. Exercise the exported byte transform on generated
 * data only. No application configuration or account data is needed. */
#include <stdint.h>

extern void *dlopen(const char *, int);
extern void *dlsym(void *, const char *);
extern int write(int, const void *, unsigned);
extern void _exit(int) __attribute__((noreturn));

typedef void (*Transform)(const char *, unsigned char *, int);

void _start(void) {
    void *library = dlopen("/data/local/tmp/inandon-ref/libsclib.so", 2);
    if (!library) _exit(2);
    Transform transform = (Transform)dlsym(library, "_Z4enc2PKcPhi");
    if (!transform) _exit(3);

    static char input[4096];
    static unsigned char output[4096];
    for (int i = 0; i < 4096; ++i)
        input[i] = (char)('!' + (i * 37 % 90));
    for (int length = 1; length <= 4096; length *= 2) {
        transform(input, output, length);
        if (write(1, output, length) != length) _exit(4);
    }
    _exit(0);
}
