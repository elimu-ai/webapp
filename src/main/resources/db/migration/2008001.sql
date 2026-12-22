# 2.8.1

UPDATE StoryBookParagraph SET originalText = REPLACE(originalText, '&nbsp;', ' ') WHERE originalText LIKE '%&nbsp;%';
