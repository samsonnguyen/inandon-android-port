/* Recognition calls use 32-bit image offsets in w0..w14. Native return
 * addresses stay on the host stack. Only the fixed stock call graph is built. */
.text
.p2align 2
.hidden hw_call
.global hw_call
.type hw_call,%function
hw_call:
    stp x19, x20, [sp, #-48]!
    stp x22, x23, [sp, #16]
    str x30, [sp, #32]
    mov x20, sp
    adrp x19, hw_space
    add x19, x19, :lo12:hw_space
    movz w22, #0x3014
    movk w22, #0x35, lsl #16
    mov x23, #0x4000000
    mov w13, #0x400000
    mov w14, wzr
    cbz w4, .Linit
    cmp w4, #1
    b.eq .Lexit
    bl .Li6914
    b .Ldone
.Linit:
    bl .Li671c
    b .Ldone
.Lexit:
    bl .Li6688
    b .Ldone
.Lfault:
    mov sp, x20
    mov w0, #-1
.Ldone:
    ldr x30, [sp, #32]
    ldp x22, x23, [sp, #16]
    ldp x19, x20, [sp], #48
    ret

/* Only r0 is returned by these libc calls. Save the translated registers. */
.Lservice:
    sub sp, sp, #160
    stp x0, x1, [sp]
    stp x2, x3, [sp, #16]
    stp x4, x5, [sp, #32]
    stp x6, x7, [sp, #48]
    stp x8, x9, [sp, #64]
    stp x10, x11, [sp, #80]
    stp x12, x13, [sp, #96]
    stp x14, x30, [sp, #112]
    mrs x16, nzcv
    str x16, [sp, #128]
    mov w3, w15
    bl hw_service
    tbnz x0, #63, .Lfault
    ldr x1, [sp, #8]
    ldp x2, x3, [sp, #16]
    ldp x4, x5, [sp, #32]
    ldp x6, x7, [sp, #48]
    ldp x8, x9, [sp, #64]
    ldp x10, x11, [sp, #80]
    ldp x12, x13, [sp, #96]
    ldp x14, x30, [sp, #112]
    ldr x16, [sp, #128]
    msr nzcv, x16
    add sp, sp, #160
    ret
#include "recognition.inc"
.size hw_call, .-hw_call

.data
.p2align 4
.hidden hw_space
.global hw_space
.type hw_space,%object
hw_space:
    .zero 0x16da8
    .incbin "recognition.bin"
    .zero 0x400004 - 0x353014
.size hw_space, .-hw_space
.section .note.GNU-stack,"",%progbits
