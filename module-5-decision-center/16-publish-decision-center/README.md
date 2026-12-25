# Video 16: Publish to Decision Center

Video: https://youtu.be/p3k70V9oO_4

- `loan-lab-16-start.zip`: import this into Rule Designer 9.5 to follow along. It is the finished loan policy project from video 15.

## In the video

1. Connect the project to Decision Center and publish it.
2. In the browser, change the minimum income from 20,000 to 22,000 (in the condition and in the message). In Rule Designer, change the fee for a small home loan from 600 to 650.
3. Synchronize: Update the income rule, Publish the fee table.
4. Conflict: 25,000 in the browser, 24,000 in Rule Designer. Take the version of the server with Override and Update.

## Your turn

In the browser, change the rate for education loans. In Rule Designer, add a rule to the package `result` that prints "Thank you". Then synchronize. Before you click, say for each line in which direction it must go.

<details>
<summary>Show the answer</summary>

The interest rate table comes in from the server: Update. The new rule goes out to the server: Publish.

</details>
