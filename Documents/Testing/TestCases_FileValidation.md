test cases:

filename method:
- if the file name is empty should throw  FileNameException
- if the file name is null should throw  FileNameException
- if the file name is not in allowed list should throw  FileNameException
- if file name has a leading dot like in ".record.pdf" should throw FileNameException
- if file name has an extension that isnt in allowed-list-ext should throw FileExtinsionException
- if file name has double extension both in allow list (e.g, record.pdf.exe) should throw FileExtinsionException

content-type:
- if file header has wildcard or sub wile card (e.g, "type=image/*" or "type=*/*") should throw FileContentException
- if file header is null should throw FileContentException
- if file header is malformed should throw FileContentException
- if real file content type is not in allowed list should throw FileContentException

size: 
not determined yet 
