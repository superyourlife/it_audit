Have something you’d like to contribute to the project? We welcome pull requests, but ask that you carefully read this document first to understand how best to submit them; what kind of changes are likely to be accepted; and what to expect from the CCM Adapt team when evaluating your submission.

Please refer back to this document as a checklist before issuing any pull request; this will save time for everyone!

## Code of Conduct

Please see our [code of conduct](./CODE_OF_CONDUCT.md).

## Importing into IDE

The following provides information on setting up a development environment that can run the sample in Spring Tool Suite 3.6.0+. Other IDE’s should work using Maven’s IDE support, but have not been tested.

- IDE Setup
- Install Spring Tool Suite 3.6.0+
- You will need the following plugins installed (can be found on the Extensions Page)
- Maven Eclipse
- Importing the project into Spring Tool Suite
- File->Import…->Maven Project

## Create your branch from master

Create your topic branch to be submitted as a pull request from master. The CCM Adapt team will consider your pull request for backporting on a case-by-case basis; you don’t need to worry about submitting anything for backporting.

## Mind the whitespace

Please carefully follow the whitespace and formatting conventions already present in the framework.

- Tabs, not spaces
- Unix (LF), not dos (CRLF) line endings
- Eliminate all trailing whitespace
- Aim to wrap code at 120 characters, but favor readability over wrapping
- Preserve existing formatting; i.e. do not reformat code for its own sake
- Search the codebase using git grep and other tools to discover common naming conventions, etc.
- UTF-8 encoding for Java sources and XML files

Whitespace management tips

- You can use the [AnyEdit Eclipse plugin](https://marketplace.eclipse.org/content/anyedit-tools) to ensure spaces are used and to clean up trailing whitespaces.
- Use git’s pre-commit.sample hook to prevent invalid whitespace from being pushed out. For more information on hooks refer to [Pro Git’s Pre-Commit Hook’s section](https://git-scm.com/book/cs/ch7-3.html).

## Use @since tags for newly-added public API types and methods

e.g. <pre> /\*\* _ … _ _ @author First Last _ @since 3.2 _ @see … _/ </pre>

## Submit JUnit test cases for all behavior changes

Search the codebase to find related unit tests and add additional `@Test` methods within.

- Any new tests should end in the name Tests (note this is plural). For example, a valid name would be FilterChainProxyTests. An invalid name would be FilterChainProxyTest.
- New test methods should not start with test. This is an old JUnit3 convention and is not necessary since the method is annotated with `@Test`.

## Squash commits

Use git rebase –interactive, git add –patch and other tools to "squash" multiple commits into atomic changes. In addition to the man pages for git, there are many resources online to help you understand how these tools work. Here is one: [https://book.git-scm.com/4_interactive_rebasing.html](https://book.git-scm.com/4_interactive_rebasing.html).

## Use real name in git commits

Please configure git to use your real name for any commits you intend to submit as pull requests.

## Format commit messages

- Keep the subject line to 50 characters or less if possible
- Do not end the subject line with a period
- In the body of the commit message, explain how things worked before this commit, what has changed, and how things work now
- Include Closes gh-<issue-number> at the end if this fixes a issue
- Avoid markdown, including back-ticks identifying code

## Run all tests prior to submission

## Submit your pull request

Subject line:

Follow the same conventions for pull request subject lines as mentioned above for commit message subject lines.

In the body:

- Explain your use case. What led you to submit this change? Why were existing mechanisms in the framework insufficient? Make a case that this is a general-purpose problem and that yours is a general-purpose solution, etc
- Add any additional information and ask questions; start a conversation, or continue one from Issues
- Mention any Issues
- Also mention that you have submitted the CLA as described above Note that for pull requests containing a single commit, Git will default the subject line and body of the pull request to match the subject line and body of the commit message. This is fine, but please also include the items above in the body of the request.
