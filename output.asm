.model small
.stack 100h
.data
name_offset equ 0
num_offset equ 2
age_offset equ 4
score_offset equ 6
num_140 dw 0
flag dw 0
sum dw 0
string0 db "Li ping", 0
sts0 dw 0
dw 5
dw 18
dd 145.0
string1 db "Wang ming", 0
sts1 dw 0
dw 6
dw 18
dd 150.0
.code
main proc
mov ax, @data
mov ds, ax
mov num_140,0
mov flag,0
mov sum,0
lea bx, string0
mov word ptr sts0 + name_offset, bx
lea bx, string1
mov word ptr sts1 + name_offset, bx
mov ax, word ptr sts1 + score_offset
cmp ax, 140
jl label0
mov flag,-1
jmp label1
label0: 
mov flag,1
label1: 
mov ah, 02h
mov dl, flag
add dl, '0'
int 21h
mov ah, 4Ch
int 21h
main endp
end main
