SimpleShell User Manual

In this shell, you have the ability to use the following commands and this manual shows what each one of them does.
This shell supports the following internal commands:

cd <directory> - Changes current working directory to target <directory>. If no argument <directory>, the current directory is shown.
clr - clears the screen.
dir <directory> - Lists the contents of <directory>.
environ - lists all the environment variables.
echo <text> - Prints <text> to the screen.
help - Displays this basic manual using 'more'.
pause - pauses shell operation until 'Enter' is pressed
quit - quit/exits the shell

Supports external commands, background execution and I/O redirection, i.e. allows you to control where command input comes from and where output is sent:

'>' - Output redirection, redirects output of a command to a file, if file does not exist. It will be created, else it is overwritten.
'>>' - Output append, redirects output to a file, but does not overwrite it. Instead it is appended to the end of the file
'<' - Input redirection, Takes input for a command from a file instead of the keyboard