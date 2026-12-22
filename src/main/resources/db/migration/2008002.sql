# 2.8.2

UPDATE StoryBookParagraph SET originalText = REPLACE(originalText, UNHEX('C2A0'), ' ') WHERE originalText LIKE CONCAT('%', UNHEX('C2A0'), '%');
